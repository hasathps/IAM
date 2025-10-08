package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyNutritionStats {
    
    private LocalDate date;
    
    // Basic Macronutrients
    private Double totalCalories;
    private Double totalProtein;
    private Double totalCarbohydrates;
    private Double totalFat;
    private Double totalFiber;
    private Double totalSugar;
    private Double totalSodium;
    private Double totalWater;
    
    // Micronutrients
    private Double totalVitaminA;
    private Double totalVitaminC;
    private Double totalVitaminD;
    private Double totalVitaminE;
    private Double totalVitaminK;
    private Double totalThiamin;
    private Double totalRiboflavin;
    private Double totalNiacin;
    private Double totalVitaminB6;
    private Double totalFolate;
    private Double totalVitaminB12;
    private Double totalBiotin;
    private Double totalPantothenicAcid;
    private Double totalCholine;
    
    // Minerals
    private Double totalCalcium;
    private Double totalIron;
    private Double totalMagnesium;
    private Double totalPhosphorus;
    private Double totalPotassium;
    private Double totalZinc;
    private Double totalCopper;
    private Double totalManganese;
    private Double totalSelenium;
    private Double totalChromium;
    private Double totalMolybdenum;
    private Double totalIodine;
    private Double totalFluoride;
    
    // Meal breakdown
    private Map<String, Double> caloriesByMealType; // BREAKFAST, LUNCH, DINNER, SNACK
    
    // Food breakdown
    private List<FoodSummary> topFoods;
    
    // Daily goals (can be set by user)
    private NutritionGoals goals;
    
    // Progress percentages
    private Map<String, Double> progressPercentages;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FoodSummary {
        private String foodName;
        private Double totalCalories;
        private Integer mealCount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NutritionGoals {
        // Basic Macronutrients
        private Double targetCalories;
        private Double targetProtein;
        private Double targetCarbohydrates;
        private Double targetFat;
        private Double targetFiber;
        private Double targetWater;
        
        // Micronutrients
        private Double targetVitaminA;
        private Double targetVitaminC;
        private Double targetVitaminD;
        private Double targetVitaminE;
        private Double targetVitaminK;
        private Double targetThiamin;
        private Double targetRiboflavin;
        private Double targetNiacin;
        private Double targetVitaminB6;
        private Double targetFolate;
        private Double targetVitaminB12;
        private Double targetBiotin;
        private Double targetPantothenicAcid;
        private Double targetCholine;
        
        // Minerals
        private Double targetCalcium;
        private Double targetIron;
        private Double targetMagnesium;
        private Double targetPhosphorus;
        private Double targetPotassium;
        private Double targetZinc;
        private Double targetCopper;
        private Double targetManganese;
        private Double targetSelenium;
        private Double targetChromium;
        private Double targetMolybdenum;
        private Double targetIodine;
        private Double targetFluoride;
    }
}
