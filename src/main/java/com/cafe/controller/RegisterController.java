package com.cafe.controller;

import com.cafe.service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {
    @FXML
    private TextField nameField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private Button registerButton;
    
    @FXML
    private Button backButton;
    
    private UserService userService;
    
    @FXML
    public void initialize() {
        userService = new UserService();
    }
    
    @FXML
    private void handleRegister() {
        try {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            
            if (!password.equals(confirmPassword)) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Пароли не совпадают");
                return;
            }
            userService.register(name, email, password);
            showAlert(Alert.AlertType.INFORMATION, "Готово", "Регистрация прошла успешно. Войдите в аккаунт.");
            navigateToLogin();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка ввода", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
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
