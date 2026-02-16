package com.cafe.controller;

import com.cafe.model.Food;
import com.cafe.service.AuthService;
import com.cafe.service.FoodService;
import com.cafe.service.RatingService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainMenuController {
    @FXML private VBox foodContainer;
    @FXML private Label welcomeLabel;
    @FXML private Button adminPanelButton;
    @FXML private Button logoutButton;
    @FXML private Button profileButton;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Button clearFilterButton;

    private FoodService foodService;
    private RatingService ratingService;

    private static final String SORT_NAME_ASC = "По названию (А–Я)";
    private static final String SORT_NAME_DESC = "По названию (Я–А)";
    private static final String SORT_PRICE_ASC = "По цене (сначала дешёвые)";
    private static final String SORT_PRICE_DESC = "По цене (сначала дорогие)";
    private static final String SORT_RATING_ASC = "По рейтингу (сначала низкие)";
    private static final String SORT_RATING_DESC = "По рейтингу (сначала высокие)";
    private static final String SORT_CATEGORY = "По категории";

    @FXML
    public void initialize() {
        foodService = new FoodService();
        ratingService = new RatingService();
        if (AuthService.isAuthenticated()) {
            welcomeLabel.setText("Добро пожаловать, " + AuthService.getCurrentUser().getName() + "!");
            adminPanelButton.setVisible(AuthService.isAdmin());
        }
        categoryCombo.getItems().add("Все категории");
        categoryCombo.getItems().addAll(foodService.getAllCategories());
        categoryCombo.getSelectionModel().select(0);
        sortCombo.getItems().addAll(SORT_NAME_ASC, SORT_NAME_DESC, SORT_PRICE_ASC, SORT_PRICE_DESC, SORT_RATING_DESC, SORT_RATING_ASC, SORT_CATEGORY);
        sortCombo.getSelectionModel().select(0);
        loadFoods();
    }

    @FXML
    public void onSearchOrFilter() {
        loadFoods();
    }

    @FXML
    public void onClearFilter() {
        searchField.clear();
        categoryCombo.getSelectionModel().select(0);
        sortCombo.getSelectionModel().select(0);
        loadFoods();
    }

    private void loadFoods() {
        try {
            String search = searchField.getText();
            String category = categoryCombo.getSelectionModel().getSelectedItem();
            String sortOption = sortCombo.getSelectionModel().getSelectedItem();
            String sortBy = "name";
            boolean sortDesc = false;
            if (SORT_NAME_DESC.equals(sortOption)) { sortBy = "name"; sortDesc = true; }
            else if (SORT_PRICE_ASC.equals(sortOption)) { sortBy = "price"; sortDesc = false; }
            else if (SORT_PRICE_DESC.equals(sortOption)) { sortBy = "price"; sortDesc = true; }
            else if (SORT_RATING_ASC.equals(sortOption)) { sortBy = "rating"; sortDesc = false; }
            else if (SORT_RATING_DESC.equals(sortOption)) { sortBy = "rating"; sortDesc = true; }
            else if (SORT_CATEGORY.equals(sortOption)) { sortBy = "category"; sortDesc = false; }

            List<Food> foods = foodService.searchSortAndFilter(
                search, category, sortBy, sortDesc,
                ratingService::getAverageScore
            );
            foodContainer.getChildren().clear();

            if (foods.isEmpty()) {
                Label noFoodLabel = new Label("Нет блюд по заданным критериям");
                noFoodLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
                foodContainer.getChildren().add(noFoodLabel);
                return;
            }

            for (Food food : foods) {
                HBox card = createFoodCard(food);
                foodContainer.getChildren().add(card);
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить список: " + e.getMessage());
        }
    }

    private HBox createFoodCard(Food food) {
        HBox card = new HBox(15);
        card.getStyleClass().add("card");
        card.setStyle("-fx-padding: 16;");
        card.setPrefWidth(Region.USE_COMPUTED_SIZE);
        card.setMaxWidth(Double.MAX_VALUE);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);
        if (food.getImageUrl() != null && !food.getImageUrl().isEmpty()) {
            try {
                imageView.setImage(new Image(food.getImageUrl()));
            } catch (Exception ignored) {
            }
        }

        VBox infoBox = new VBox(6);
        infoBox.setPrefWidth(Region.USE_COMPUTED_SIZE);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label nameLabel = new Label(food.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        Label categoryLabel = new Label(food.getCategory());
        categoryLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        double avg = ratingService.getAverageScore(food.getId());
        long count = ratingService.getRatingCount(food.getId());
        String ratingText = count > 0 ? String.format("%.1f ★ (%d)", avg, count) : "Нет оценок";
        Label ratingLabel = new Label(ratingText);
        ratingLabel.getStyleClass().add("rating-stars");

        Label priceLabel = new Label(String.format("%.2f ₽", food.getPrice()));
        priceLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1a472a;");

        infoBox.getChildren().addAll(nameLabel, categoryLabel, ratingLabel, priceLabel);

        Button viewButton = new Button("Подробнее");
        viewButton.getStyleClass().add("btn-primary");
        viewButton.setOnAction(e -> viewFoodDetails(food.getId()));

        card.getChildren().addAll(imageView, infoBox, viewButton);
        return card;
    }

    private void viewFoodDetails(Long foodId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/food-detail.fxml"));
            Parent root = loader.load();
            FoodDetailController controller = loader.getController();
            controller.setFoodId(foodId);
            Stage stage = (Stage) foodContainer.getScene().getWindow();
            stage.setScene(new Scene(root, 700, 600));
            stage.setTitle("Блюдо — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть страницу блюда");
        }
    }

    @FXML
    private void handleAdminPanel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/admin-dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) adminPanelButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Панель админа — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть панель админа");
        }
    }

    @FXML
    private void handleProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/profile.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) profileButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Мой профиль — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть профиль");
        }
    }

    @FXML
    private void handleLogout() {
        AuthService.logout();
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Вход — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть экран входа");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
