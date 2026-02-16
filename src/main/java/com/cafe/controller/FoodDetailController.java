package com.cafe.controller;

import com.cafe.model.Food;
import com.cafe.model.Rating;
import com.cafe.service.AuthService;
import com.cafe.service.FoodService;
import com.cafe.service.RatingService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FoodDetailController {
    @FXML private Label nameLabel;
    @FXML private Label categoryLabel;
    @FXML private Label priceLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label ratingLabel;
    @FXML private ImageView foodImageView;
    @FXML private ComboBox<Integer> scoreCombo;
    @FXML private javafx.scene.control.TextField commentField;
    @FXML private Button submitRatingButton;
    @FXML private VBox reviewsContainer;
    @FXML private Button backButton;

    private FoodService foodService = new FoodService();
    private RatingService ratingService = new RatingService();
    private Long foodId;

    @FXML
    public void initialize() {
        scoreCombo.getItems().setAll(1, 2, 3, 4, 5);
        scoreCombo.getSelectionModel().select(4);
    }

    public void setFoodId(Long foodId) {
        this.foodId = foodId;
        loadFoodDetails();
    }

    private void loadFoodDetails() {
        try {
            Food food = foodService.getFoodById(foodId).orElseThrow(() -> new IllegalArgumentException("Food not found"));
            nameLabel.setText(food.getName());
            categoryLabel.setText("Категория: " + food.getCategory());
            priceLabel.setText(String.format("%.2f ₽", food.getPrice()));
            descriptionLabel.setText(food.getDescription() != null && !food.getDescription().isEmpty() ? food.getDescription() : "Нет описания.");
            if (food.getImageUrl() != null && !food.getImageUrl().isEmpty()) {
                try {
                    foodImageView.setImage(new Image(food.getImageUrl()));
                } catch (Exception ignored) {}
            }
            updateRatingSummary();
            loadReviews();
            prefillUserRating();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void updateRatingSummary() {
        double avg = ratingService.getAverageScore(foodId);
        long count = ratingService.getRatingCount(foodId);
        ratingLabel.setText(count > 0 ? String.format("%.1f ★ (%d оценок)", avg, count) : "Пока нет оценок");
    }

    private void prefillUserRating() {
        if (AuthService.getCurrentUser() == null) {
            submitRatingButton.setDisable(true);
            scoreCombo.setDisable(true);
            commentField.setDisable(true);
            return;
        }
        ratingService.getRatingsForFood(foodId).stream()
            .filter(r -> r.getUser().getId().equals(AuthService.getCurrentUser().getId()))
            .findFirst()
            .ifPresent(r -> {
                scoreCombo.getSelectionModel().select(Integer.valueOf(r.getScore()));
                commentField.setText(r.getComment() != null ? r.getComment() : "");
            });
    }

    private void loadReviews() {
        reviewsContainer.getChildren().clear();
        List<Rating> list = ratingService.getRatingsForFood(foodId);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Rating r : list) {
            VBox row = new VBox(4);
            row.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 10; -fx-background-radius: 6;");
            row.setPadding(new Insets(8));
            String name = r.getUser() != null ? r.getUser().getName() : "User";
            Label header = new Label(name + " • " + r.getScore() + " ★ • " + r.getCreatedAt().format(fmt));
            header.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
            Label comment = new Label(r.getComment() != null && !r.getComment().isEmpty() ? r.getComment() : "(без комментария)");
            comment.setStyle("-fx-text-fill: #555;");
            comment.setWrapText(true);
            row.getChildren().addAll(header, comment);
            reviewsContainer.getChildren().add(row);
        }
        if (list.isEmpty()) {
            Label empty = new Label("Пока нет отзывов.");
            empty.setStyle("-fx-text-fill: #888;");
            reviewsContainer.getChildren().add(empty);
        }
    }

    @FXML
    private void handleSubmitRating() {
        if (AuthService.getCurrentUser() == null) return;
        Integer score = scoreCombo.getSelectionModel().getSelectedItem();
        if (score == null) {
            showAlert(Alert.AlertType.WARNING, "Оценка", "Выберите балл.");
            return;
        }
        try {
            ratingService.saveOrUpdate(
                AuthService.getCurrentUser().getId(),
                foodId,
                score,
                commentField.getText()
            );
            showAlert(Alert.AlertType.INFORMATION, "Оценка", "Спасибо! Ваша оценка сохранена.");
            updateRatingSummary();
            loadReviews();
            prefillUserRating();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/main-menu.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Cafe Manager");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load menu.");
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
