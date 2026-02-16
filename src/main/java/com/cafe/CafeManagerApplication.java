package com.cafe;

import com.cafe.config.HibernateUtil;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class CafeManagerApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize Hibernate (may throw if DB unavailable)
            HibernateUtil.getSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка базы данных", "Не удалось подключиться к PostgreSQL.\n\n"
                    + "Убедитесь, что:\n"
                    + "• PostgreSQL запущен (например: docker-postgresql.bat)\n"
                    + "• В src/main/resources/application.properties указаны верные url, логин и пароль.\n\n"
                    + "Текст ошибки: " + e.getMessage());
            Platform.exit();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/login.fxml"));
            Parent root = loader.load();
            primaryStage.setTitle("Вход — Меню кафе");
            primaryStage.setScene(new Scene(root, 600, 500));
            primaryStage.setResizable(false);
            primaryStage.show();

            primaryStage.setOnCloseRequest(e -> HibernateUtil.shutdown());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка запуска", "Не удалось загрузить окно входа.\n\n" + e.getMessage());
            Platform.exit();
        }
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
