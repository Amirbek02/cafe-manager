package com.cafe.controller;

import com.cafe.model.Food;
import com.cafe.service.AuthService;
import com.cafe.service.FoodService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminPanelController {
    @FXML
    private TableView<Food> foodTable;
    
    @FXML
    private TableColumn<Food, Long> idColumn;
    
    @FXML
    private TableColumn<Food, String> nameColumn;
    
    @FXML
    private TableColumn<Food, String> categoryColumn;
    
    @FXML
    private TableColumn<Food, Double> priceColumn;
    
    @FXML
    private Button addButton;
    
    @FXML
    private Button editButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button backButton;
    @FXML
    private Button dashboardButton;
    @FXML
    private TextField adminSearchField;
    @FXML
    private ComboBox<String> adminSortCombo;

    @FXML
    private TextField nameField;
    
    @FXML
    private TextArea descriptionField;
    
    @FXML
    private TextField priceField;
    
    @FXML
    private TextField categoryField;
    
    @FXML
    private TextField imageUrlField;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private VBox formContainer;
    
    private FoodService foodService;
    private ObservableList<Food> foodList;
    private List<Food> fullFoodList;
    private Food selectedFood;
    private boolean isEditMode = false;

    private static final String SORT_NAME_ASC = "По названию (А–Я)";
    private static final String SORT_NAME_DESC = "По названию (Я–А)";
    private static final String SORT_PRICE_ASC = "По цене (↑)";
    private static final String SORT_PRICE_DESC = "По цене (↓)";
    private static final String SORT_CATEGORY = "По категории";

    @FXML
    public void initialize() {
        foodService = new FoodService();
        foodList = FXCollections.observableArrayList();
        if (!AuthService.isAdmin()) {
            showAlert(Alert.AlertType.ERROR, "Доступ запрещён", "Только администраторы могут открывать эту панель");
            navigateToMainMenu();
            return;
        }
        adminSortCombo.getItems().addAll(SORT_NAME_ASC, SORT_NAME_DESC, SORT_PRICE_ASC, SORT_PRICE_DESC, SORT_CATEGORY);
        adminSortCombo.getSelectionModel().select(0);
        setupTable();
        loadFoods();
        hideForm();
    }

    @FXML
    public void onAdminSearch() {
        applySearchAndSort();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        
        foodTable.setItems(foodList);
        foodTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedFood = newSelection;
        });
    }
    
    private void loadFoods() {
        try {
            fullFoodList = foodService.getAllFoods();
            applySearchAndSort();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить список блюд: " + e.getMessage());
        }
    }

    private void applySearchAndSort() {
        if (fullFoodList == null) return;
        String search = adminSearchField.getText();
        String sortOption = adminSortCombo.getSelectionModel().getSelectedItem();
        List<Food> filtered = fullFoodList.stream()
            .filter(f -> search == null || search.trim().isEmpty() || f.getName().toLowerCase().contains(search.trim().toLowerCase()))
            .collect(Collectors.toList());
        Comparator<Food> cmp = null;
        if (SORT_NAME_DESC.equals(sortOption)) cmp = Comparator.comparing(Food::getName, String.CASE_INSENSITIVE_ORDER).reversed();
        else if (SORT_PRICE_ASC.equals(sortOption)) cmp = Comparator.comparing(Food::getPrice);
        else if (SORT_PRICE_DESC.equals(sortOption)) cmp = Comparator.comparing(Food::getPrice).reversed();
        else if (SORT_CATEGORY.equals(sortOption)) cmp = Comparator.comparing(Food::getCategory, String.CASE_INSENSITIVE_ORDER);
        else cmp = Comparator.comparing(Food::getName, String.CASE_INSENSITIVE_ORDER);
        filtered = filtered.stream().sorted(cmp).collect(Collectors.toList());
        foodList.clear();
        foodList.addAll(filtered);
    }
    
    @FXML
    private void handleAdd() {
        isEditMode = false;
        selectedFood = null;
        clearForm();
        showForm();
    }
    
    @FXML
    private void handleEdit() {
        if (selectedFood == null) {
            showAlert(Alert.AlertType.WARNING, "Нет выбора", "Выберите блюдо для редактирования");
            return;
        }
        isEditMode = true;
        populateForm(selectedFood);
        showForm();
    }

    @FXML
    private void handleDelete() {
        if (selectedFood == null) {
            showAlert(Alert.AlertType.WARNING, "Нет выбора", "Выберите блюдо для удаления");
            return;
        }
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Подтверждение удаления");
        confirmAlert.setHeaderText("Удалить блюдо?");
        confirmAlert.setContentText("Вы уверены, что хотите удалить: " + selectedFood.getName() + "?");
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                foodService.deleteFood(selectedFood.getId());
                loadFoods();
                showAlert(Alert.AlertType.INFORMATION, "Готово", "Блюдо удалено");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleSave() {
        try {
            String name = nameField.getText();
            String description = descriptionField.getText();
            Double price = Double.parseDouble(priceField.getText());
            String category = categoryField.getText();
            String imageUrl = imageUrlField.getText();
            
            if (isEditMode && selectedFood != null) {
                foodService.updateFood(selectedFood.getId(), name, description, price, category, imageUrl);
                showAlert(Alert.AlertType.INFORMATION, "Готово", "Блюдо обновлено");
            } else {
                foodService.createFood(name, description, price, category, imageUrl);
                showAlert(Alert.AlertType.INFORMATION, "Готово", "Блюдо добавлено");
            }
            loadFoods();
            hideForm();
            clearForm();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка ввода", "Укажите корректную цену");
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка ввода", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", e.getMessage());
        }
    }
    
    @FXML
    private void handleCancel() {
        hideForm();
        clearForm();
        isEditMode = false;
        selectedFood = null;
    }
    
    @FXML
    private void handleBack() {
        navigateToMainMenu();
    }

    @FXML
    private void handleDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/admin-dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Панель админа — Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть дашборд.");
        }
    }
    
    private void populateForm(Food food) {
        nameField.setText(food.getName());
        descriptionField.setText(food.getDescription() != null ? food.getDescription() : "");
        priceField.setText(String.valueOf(food.getPrice()));
        categoryField.setText(food.getCategory());
        imageUrlField.setText(food.getImageUrl() != null ? food.getImageUrl() : "");
    }
    
    private void clearForm() {
        nameField.clear();
        descriptionField.clear();
        priceField.clear();
        categoryField.clear();
        imageUrlField.clear();
    }
    
    private void showForm() {
        formContainer.setVisible(true);
        formContainer.setManaged(true);
    }
    
    private void hideForm() {
        formContainer.setVisible(false);
        formContainer.setManaged(false);
    }
    
    private void navigateToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cafe/ui/main-menu.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Меню кафе");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть меню");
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
