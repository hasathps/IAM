package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutritionResponse {
    
    private String foodName;
    
    // Basic Macronutrients
    private Double calories;
    private Double protein; // in grams
    private Double carbohydrates; // in grams
    private Double fat; // in grams
    private Double fiber; // in grams
    private Double sugar; // in grams
    private Double sodium; // in mg
    private Double water; // in ml
    
    // Micronutrients (in mg unless specified)
    private Double vitaminA; // in mcg
    private Double vitaminC; // in mg
    private Double vitaminD; // in mcg
    private Double vitaminE; // in mg
    private Double vitaminK; // in mcg
    private Double thiamin; // B1 in mg
    private Double riboflavin; // B2 in mg
    private Double niacin; // B3 in mg
    private Double vitaminB6; // in mg
    private Double folate; // in mcg
    private Double vitaminB12; // in mcg
    private Double biotin; // in mcg
    private Double pantothenicAcid; // B5 in mg
    private Double choline; // in mg
    
    // Minerals (in mg unless specified)
    private Double calcium; // in mg
    private Double iron; // in mg
    private Double magnesium; // in mg
    private Double phosphorus; // in mg
    private Double potassium; // in mg
    private Double zinc; // in mg
    private Double copper; // in mg
    private Double manganese; // in mg
    private Double selenium; // in mcg
    private Double chromium; // in mcg
    private Double molybdenum; // in mcg
    private Double iodine; // in mcg
    private Double fluoride; // in mg
    
    // Additional nutrients
    private Map<String, Double> additionalNutrients;
    
    private String confidence; // AI confidence level
}
