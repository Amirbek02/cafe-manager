package com.cafe.controller;

import com.cafe.model.Rating;
import com.cafe.model.User;
import com.cafe.service.AuthService;
import com.cafe.service.RatingService;
import com.cafe.service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class ProfileController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button saveProfileButton;
    @FXML private Button changePasswordButton;
    @FXML private Button backButton;
    @FXML private VBox myRatingsContainer;

    private UserService userService = new UserService();
    private RatingService ratingService = new RatingService();

    @FXML
    public void initialize() {
        User user = AuthService.getCurrentUser();
        if (user != null) {
            nameField.setText(user.getName());
            emailField.setText(user.getEmail());
        }
        loadMyRatings();
    }

    private void loadMyRatings() {
        myRatingsContainer.getChildren().clear();
        User user = AuthService.getCurrentUser();
        if (user == null) return;
        List<Rating> list = ratingService.getRatingsByUserId(user.getId());
        for (Rating r : list) {
            String foodName = r.getFood() != null ? r.getFood().getName() : "?";
            String comment = r.getComment() != null && !r.getComment().isEmpty() ? r.getComment() : "";
            javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(12);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.setPadding(new Insets(8));
            row.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 6;");
            Label lbl = new Label(foodName + " — " + r.getScore() + " ★" + (comment.isEmpty() ? "" : " — " + comment));
            lbl.setWrapText(true);
            lbl.setMaxWidth(320);
            Button goBtn = new Button("Перейти");
            goBtn.getStyleClass().add("btn-primary");
            Long foodId = r.getFood() != null ? r.getFood().getId() : null;
            if (foodId != null) {
                goBtn.setOnAction(e -> openFoodDetail(foodId));
            }
            row.getChildren().addAll(lbl, goBtn);
            myRatingsContainer.getChildren().add(row);
        }
        if (list.isEmpty()) {
            Label empty = new Label("Вы ещё не оценивали блюда.");
            empty.setStyle("-fx-text-fill: #888;");
            myRatingsContainer.getChildren().add(empty);
        }
    }

    private void openFoodDetail(Long foodId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/food-detail.fxml"));
            Parent root = loader.load();
            FoodDetailController ctrl = loader.getController();
            ctrl.setFoodId(foodId);
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 700, 600));
            stage.setTitle("Блюдо — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть страницу блюда.");
        }
    }

    @FXML
    private void handleSaveProfile() {
        try {
            User user = AuthService.getCurrentUser();
            if (user == null) return;
            User updated = userService.updateProfile(user.getId(), nameField.getText(), emailField.getText());
            AuthService.setCurrentUser(updated);
            showAlert(Alert.AlertType.INFORMATION, "Профиль", "Данные сохранены.");
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleChangePassword() {
        String newP = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();
        if (!newP.equals(confirm)) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Пароли не совпадают.");
            return;
        }
        try {
            User user = AuthService.getCurrentUser();
            if (user == null) return;
            userService.updatePassword(user.getId(), currentPasswordField.getText(), newP);
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            showAlert(Alert.AlertType.INFORMATION, "Пароль", "Пароль успешно изменён.");
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        navigateToMainMenu();
    }

    private void navigateToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/main-menu.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть меню.");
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
