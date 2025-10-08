package com.iam.controller;

import com.iam.dto.DailyNutritionStats;
import com.iam.dto.MealRequest;
import com.iam.dto.MessageResponse;
import com.iam.model.Meal;
import com.iam.security.UserDetailsImpl;
import com.iam.service.MealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/meals")
public class MealController {
    
    @Autowired
    private MealService mealService;
    
    @PostMapping("/add")
    public ResponseEntity<?> addMeal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody MealRequest mealRequest) {
        try {
            Meal meal = mealService.addMeal(userDetails.getId(), mealRequest);
            return ResponseEntity.ok(meal);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error adding meal: " + e.getMessage()));
        }
    }
    
    @GetMapping("/daily")
    public ResponseEntity<?> getDailyMeals(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            LocalDate targetDate = date != null ? date : LocalDate.now();
            List<Meal> meals = mealService.getMealsByDate(userDetails.getId(), targetDate);
            return ResponseEntity.ok(meals);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching daily meals: " + e.getMessage()));
        }
    }
    
    @GetMapping("/daily/stats")
    public ResponseEntity<?> getDailyNutritionStats(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            LocalDate targetDate = date != null ? date : LocalDate.now();
            DailyNutritionStats stats = mealService.getDailyNutritionStats(userDetails.getId(), targetDate);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching nutrition stats: " + e.getMessage()));
        }
    }
    
    @GetMapping("/meal-type")
    public ResponseEntity<?> getMealsByType(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String mealType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            LocalDate targetDate = date != null ? date : LocalDate.now();
            List<Meal> meals = mealService.getMealsByMealType(userDetails.getId(), targetDate, mealType);
            return ResponseEntity.ok(meals);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching meals by type: " + e.getMessage()));
        }
    }
    
    @GetMapping("/range")
    public ResponseEntity<?> getMealsByDateRange(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<Meal> meals = mealService.getMealsByDateRange(userDetails.getId(), startDate, endDate);
            return ResponseEntity.ok(meals);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching meals by date range: " + e.getMessage()));
        }
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllMeals(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            List<Meal> meals = mealService.getAllMeals(userDetails.getId());
            return ResponseEntity.ok(meals);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error fetching all meals: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMeal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @RequestBody MealRequest mealRequest) {
        try {
            Meal meal = mealService.updateMeal(id, userDetails.getId(), mealRequest);
            return ResponseEntity.ok(meal);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error updating meal: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id) {
        try {
            mealService.deleteMeal(id, userDetails.getId());
            return ResponseEntity.ok(new MessageResponse("Meal deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new MessageResponse("Error deleting meal: " + e.getMessage()));
        }
    }
}
