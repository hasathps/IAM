package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MealRequest {
    
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK, OTHER
    
    // Support for single food (backward compatibility)
    private String foodDescription; // e.g., "100g of rice"
    private Double quantity;
    private String unit;
    
    // Support for multiple foods
    private List<FoodItemRequest> foodItems;
    
    private LocalDate date;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FoodItemRequest {
        private String description; // e.g., "100g of rice", "50g of dhal"
        private Double quantity;
        private String unit;
    }
}
