package com.cafe.service;

import com.cafe.model.Food;
import com.cafe.model.Rating;
import com.cafe.model.User;
import com.cafe.repository.RatingRepository;
import com.cafe.repository.FoodRepository;
import com.cafe.repository.UserRepository;

import java.util.List;

public class RatingService {
    private final RatingRepository ratingRepository = new RatingRepository();
    private final FoodRepository foodRepository = new FoodRepository();
    private final UserRepository userRepository = new UserRepository();

    public Rating saveOrUpdate(Long userId, Long foodId, int score, String comment) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        Food food = foodRepository.findById(foodId).orElseThrow(() -> new IllegalArgumentException("Блюдо не найдено"));

        Rating rating = ratingRepository.findByUserAndFood(userId, foodId).orElse(new Rating());
        rating.setUser(user);
        rating.setFood(food);
        rating.setScore(score);
        rating.setComment(comment != null ? comment.trim() : "");

        return ratingRepository.save(rating);
    }

    public List<Rating> getRatingsForFood(Long foodId) {
        return ratingRepository.findByFoodId(foodId);
    }

    public double getAverageScore(Long foodId) {
        return ratingRepository.getAverageScoreByFoodId(foodId);
    }

    public long getRatingCount(Long foodId) {
        return ratingRepository.countByFoodId(foodId);
    }

    public List<Rating> getRecentRatings(int limit) {
        return ratingRepository.findRecent(limit);
    }

    public long getTotalRatingsCount() {
        return ratingRepository.countAll();
    }

    public double getGlobalAverageScore() {
        return ratingRepository.getGlobalAverageScore();
    }

    public long getCountByScore(int score) {
        return ratingRepository.countByScore(score);
    }

    public List<Object[]> getCountByFoodName() {
        return ratingRepository.countByFoodName();
    }

    public List<Rating> getRatingsByUserId(Long userId) {
        return ratingRepository.findByUserId(userId);
    }
}
