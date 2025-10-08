package com.iam.repository;

import com.iam.model.Meal;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MealRepository extends MongoRepository<Meal, String> {
    
    List<Meal> findByUserIdOrderByDateDesc(String userId);
    
    List<Meal> findByUserIdAndDateBetweenOrderByDateDesc(String userId, LocalDate startDate, LocalDate endDate);
    
    List<Meal> findByUserIdAndDateOrderByCreatedAtDesc(String userId, LocalDate date);
    
    List<Meal> findByUserIdAndDateAndMealTypeOrderByCreatedAtDesc(String userId, LocalDate date, String mealType);
    
    @Query("{'userId': ?0, 'date': ?1}")
    List<Meal> findDailyMeals(String userId, LocalDate date);
    
    void deleteByIdAndUserId(String id, String userId);
}
