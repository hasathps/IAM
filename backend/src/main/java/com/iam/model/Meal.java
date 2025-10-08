package com.iam.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "meals")
public class Meal {
    
    @Id
    private String id;
    
    private String userId;
    
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    
    private String foodDescription; // e.g., "100g of rice"
    
    private Double quantity; // 100
    
    private String unit; // g, ml, cups, etc.
    
    private String foodName; // rice (extracted by AI)
    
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
    
    // Additional nutrients (stored as key-value pairs)
    private Map<String, Double> additionalNutrients;
    
    // Support for multiple foods in one meal entry
    private java.util.List<FoodItem> foodItems;
    
    private LocalDate date;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
