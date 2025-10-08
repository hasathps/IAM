package com.iam.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodItem {
    
    private String foodName;
    private String description; // e.g., "100g of rice"
    private Double quantity;
    private String unit;
    
    // Nutritional information for this specific food item
    private Double calories;
    private Double protein;
    private Double carbohydrates;
    private Double fat;
    private Double fiber;
    private Double sugar;
    private Double sodium;
    private Double water;
    
    // Micronutrients
    private Double vitaminA;
    private Double vitaminC;
    private Double vitaminD;
    private Double vitaminE;
    private Double vitaminK;
    private Double thiamin;
    private Double riboflavin;
    private Double niacin;
    private Double vitaminB6;
    private Double folate;
    private Double vitaminB12;
    private Double biotin;
    private Double pantothenicAcid;
    private Double choline;
    
    // Minerals
    private Double calcium;
    private Double iron;
    private Double magnesium;
    private Double phosphorus;
    private Double potassium;
    private Double zinc;
    private Double copper;
    private Double manganese;
    private Double selenium;
    private Double chromium;
    private Double molybdenum;
    private Double iodine;
    private Double fluoride;
    
    // Additional nutrients
    private Map<String, Double> additionalNutrients;
}
