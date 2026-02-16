package com.cafe.service;

import com.cafe.model.Food;
import com.cafe.repository.FoodRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FoodService {
    private final FoodRepository foodRepository;
    
    public FoodService() {
        this.foodRepository = new FoodRepository();
    }
    
    public Food createFood(String name, String description, Double price, String category, String imageUrl) {
        // Validate input
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название блюда не может быть пустым");
        }
        if (price == null || price <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше 0");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Укажите категорию");
        }
        
        Food food = new Food(
            name.trim(),
            description != null ? description.trim() : "",
            price,
            category.trim(),
            imageUrl != null ? imageUrl.trim() : ""
        );
        
        return foodRepository.save(food);
    }
    
    public Food updateFood(Long id, String name, String description, Double price, String category, String imageUrl) {
        Optional<Food> foodOpt = foodRepository.findById(id);
        if (foodOpt.isEmpty()) {
            throw new IllegalArgumentException("Блюдо не найдено");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название блюда не может быть пустым");
        }
        if (price == null || price <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше 0");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Укажите категорию");
        }
        
        Food food = foodOpt.get();
        food.setName(name.trim());
        food.setDescription(description != null ? description.trim() : "");
        food.setPrice(price);
        food.setCategory(category.trim());
        food.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
        
        return foodRepository.update(food);
    }
    
    public void deleteFood(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Не указан ID блюда");
        }
        foodRepository.delete(id);
    }
    
    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }
    
    public Optional<Food> getFoodById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Не указан ID блюда");
        }
        return foodRepository.findById(id);
    }

    public List<String> getAllCategories() {
        return foodRepository.findDistinctCategories();
    }

    public List<Food> searchSortAndFilter(String searchName, String category, String sortBy, boolean sortDesc,
                                          java.util.function.Function<Long, Double> ratingGetter) {
        List<Food> list = foodRepository.findAll();
        if (searchName != null && !searchName.trim().isEmpty()) {
            String lower = searchName.trim().toLowerCase();
            list = list.stream().filter(f -> f.getName().toLowerCase().contains(lower)).collect(Collectors.toList());
        }
        if (category != null && !category.isEmpty() && !"Все категории".equals(category)) {
            list = list.stream().filter(f -> category.equals(f.getCategory())).collect(Collectors.toList());
        }
        Comparator<Food> cmp = null;
        if ("name".equals(sortBy)) {
            cmp = Comparator.comparing(Food::getName, String.CASE_INSENSITIVE_ORDER);
        } else if ("price".equals(sortBy)) {
            cmp = Comparator.comparing(Food::getPrice);
        } else if ("rating".equals(sortBy) && ratingGetter != null) {
            cmp = Comparator.comparing(f -> ratingGetter.apply(f.getId()));
        } else if ("category".equals(sortBy)) {
            cmp = Comparator.comparing(Food::getCategory, String.CASE_INSENSITIVE_ORDER);
        }
        if (cmp != null) {
            if (sortDesc) cmp = cmp.reversed();
            list = list.stream().sorted(cmp).collect(Collectors.toList());
        }
        return list;
    }
}
