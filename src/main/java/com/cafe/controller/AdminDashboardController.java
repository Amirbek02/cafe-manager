package com.cafe.controller;

import com.cafe.model.Rating;
import com.cafe.service.AuthService;
import com.cafe.service.RatingService;
import com.cafe.repository.UserRepository;
import com.cafe.repository.FoodRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class AdminDashboardController {
    @FXML private Label totalUsersLabel;
    @FXML private Label totalFoodsLabel;
    @FXML private Label totalRatingsLabel;
    @FXML private Label avgRatingLabel;
    @FXML private PieChart ratingDistributionChart;
    @FXML private BarChart<String, Number> ratingsPerFoodChart;
    @FXML private TableView<Rating> recentRatingsTable;
    @FXML private javafx.scene.control.Button backButton;
    @FXML private javafx.scene.control.Button foodsButton;

    private final UserRepository userRepository = new UserRepository();
    private final FoodRepository foodRepository = new FoodRepository();
    private final RatingService ratingService = new RatingService();

    @FXML
    public void initialize() {
        if (!AuthService.isAdmin()) {
            navigateToMainMenu();
            return;
        }
        loadStats();
        loadRatingDistribution();
        loadRatingsPerFood();
        loadRecentRatings();
    }

    private void loadStats() {
        totalUsersLabel.setText(String.valueOf(userRepository.count()));
        totalFoodsLabel.setText(String.valueOf(foodRepository.count()));
        long totalRatings = ratingService.getTotalRatingsCount();
        totalRatingsLabel.setText(String.valueOf(totalRatings));
        double avg = ratingService.getGlobalAverageScore();
        avgRatingLabel.setText(totalRatings > 0 ? String.format("%.1f", avg) : "—");
    }

    private void loadRatingDistribution() {
        ratingDistributionChart.getData().clear();
        for (int i = 1; i <= 5; i++) {
            long count = ratingService.getCountByScore(i);
            ratingDistributionChart.getData().add(new PieChart.Data(i + " ★", count));
        }
    }

    private void loadRatingsPerFood() {
        List<Object[]> data = ratingService.getCountByFoodName();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Object[] row : data) {
            String name = (String) row[0];
            Number count = (Number) row[1];
            series.getData().add(new XYChart.Data<>(name, count));
        }
        ratingsPerFoodChart.getData().clear();
        ratingsPerFoodChart.getData().add(series);
    }

    private void loadRecentRatings() {
        TableColumn<Rating, String> userCol = new TableColumn<>("Пользователь");
        userCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getUser().getName()));
        TableColumn<Rating, String> foodCol = new TableColumn<>("Блюдо");
        foodCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFood().getName()));
        TableColumn<Rating, Number> scoreCol = new TableColumn<>("Оценка");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));
        TableColumn<Rating, String> commentCol = new TableColumn<>("Комментарий");
        commentCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            c.getValue().getComment() != null ? c.getValue().getComment() : ""));
        recentRatingsTable.getColumns().setAll(userCol, foodCol, scoreCol, commentCol);
        recentRatingsTable.setItems(FXCollections.observableList(ratingService.getRecentRatings(20)));
    }

    @FXML
    private void handleBack() {
        navigateToMainMenu();
    }

    @FXML
    private void handleFoods() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/admin-panel.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) foodsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Управление блюдами — Меню кафе");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navigateToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/main-menu.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Меню кафе");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
