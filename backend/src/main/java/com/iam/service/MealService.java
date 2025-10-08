package com.iam.service;

import com.iam.dto.DailyNutritionStats;
import com.iam.dto.MealRequest;
import com.iam.dto.NutritionResponse;
import com.iam.model.FoodItem;
import com.iam.model.Meal;
import com.iam.repository.MealRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MealService {
    
    @Autowired
    private MealRepository mealRepository;
    
    @Autowired
    private AINutritionService aiNutritionService;
    
    public Meal addMeal(String userId, MealRequest request) {
        Meal meal = new Meal();
        meal.setUserId(userId);
        meal.setMealType(request.getMealType());
        meal.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        
        // Handle multiple foods or single food
        if (request.getFoodItems() != null && !request.getFoodItems().isEmpty()) {
            // Multiple foods in one meal
            List<FoodItem> foodItems = new ArrayList<>();
            double totalCalories = 0.0;
            double totalProtein = 0.0;
            double totalCarbohydrates = 0.0;
            double totalFat = 0.0;
            double totalFiber = 0.0;
            double totalSugar = 0.0;
            double totalSodium = 0.0;
            double totalWater = 0.0;
            
            // Micronutrients totals
            double totalVitaminA = 0.0, totalVitaminC = 0.0, totalVitaminD = 0.0, totalVitaminE = 0.0, totalVitaminK = 0.0;
            double totalThiamin = 0.0, totalRiboflavin = 0.0, totalNiacin = 0.0, totalVitaminB6 = 0.0, totalFolate = 0.0;
            double totalVitaminB12 = 0.0, totalBiotin = 0.0, totalPantothenicAcid = 0.0, totalCholine = 0.0;
            
            // Minerals totals
            double totalCalcium = 0.0, totalIron = 0.0, totalMagnesium = 0.0, totalPhosphorus = 0.0, totalPotassium = 0.0;
            double totalZinc = 0.0, totalCopper = 0.0, totalManganese = 0.0, totalSelenium = 0.0, totalChromium = 0.0;
            double totalMolybdenum = 0.0, totalIodine = 0.0, totalFluoride = 0.0;
            
            StringBuilder combinedDescription = new StringBuilder();
            
            for (MealRequest.FoodItemRequest foodItemRequest : request.getFoodItems()) {
                // Create the full description with quantity for AI analysis
                String fullDescription = foodItemRequest.getDescription();
                if (foodItemRequest.getQuantity() != null && foodItemRequest.getUnit() != null) {
                    fullDescription = foodItemRequest.getQuantity() + foodItemRequest.getUnit() + " of " + foodItemRequest.getDescription();
                }
                
                // Analyze each food item with the full description
                NutritionResponse nutrition = aiNutritionService.analyzeNutrition(fullDescription);
                
                // Create FoodItem
                FoodItem foodItem = new FoodItem();
                foodItem.setFoodName(nutrition.getFoodName());
                foodItem.setDescription(fullDescription);
                foodItem.setQuantity(foodItemRequest.getQuantity());
                foodItem.setUnit(foodItemRequest.getUnit());
                
                // Set nutrition data for this food item (already calculated for the specific quantity)
                setFoodItemNutrition(foodItem, nutrition);
                foodItems.add(foodItem);
                
                // Add to totals
                totalCalories += nutrition.getCalories() != null ? nutrition.getCalories() : 0.0;
                totalProtein += nutrition.getProtein() != null ? nutrition.getProtein() : 0.0;
                totalCarbohydrates += nutrition.getCarbohydrates() != null ? nutrition.getCarbohydrates() : 0.0;
                totalFat += nutrition.getFat() != null ? nutrition.getFat() : 0.0;
                totalFiber += nutrition.getFiber() != null ? nutrition.getFiber() : 0.0;
                totalSugar += nutrition.getSugar() != null ? nutrition.getSugar() : 0.0;
                totalSodium += nutrition.getSodium() != null ? nutrition.getSodium() : 0.0;
                totalWater += nutrition.getWater() != null ? nutrition.getWater() : 0.0;
                
                // Add micronutrients to totals
                totalVitaminA += nutrition.getVitaminA() != null ? nutrition.getVitaminA() : 0.0;
                totalVitaminC += nutrition.getVitaminC() != null ? nutrition.getVitaminC() : 0.0;
                totalVitaminD += nutrition.getVitaminD() != null ? nutrition.getVitaminD() : 0.0;
                totalVitaminE += nutrition.getVitaminE() != null ? nutrition.getVitaminE() : 0.0;
                totalVitaminK += nutrition.getVitaminK() != null ? nutrition.getVitaminK() : 0.0;
                totalThiamin += nutrition.getThiamin() != null ? nutrition.getThiamin() : 0.0;
                totalRiboflavin += nutrition.getRiboflavin() != null ? nutrition.getRiboflavin() : 0.0;
                totalNiacin += nutrition.getNiacin() != null ? nutrition.getNiacin() : 0.0;
                totalVitaminB6 += nutrition.getVitaminB6() != null ? nutrition.getVitaminB6() : 0.0;
                totalFolate += nutrition.getFolate() != null ? nutrition.getFolate() : 0.0;
                totalVitaminB12 += nutrition.getVitaminB12() != null ? nutrition.getVitaminB12() : 0.0;
                totalBiotin += nutrition.getBiotin() != null ? nutrition.getBiotin() : 0.0;
                totalPantothenicAcid += nutrition.getPantothenicAcid() != null ? nutrition.getPantothenicAcid() : 0.0;
                totalCholine += nutrition.getCholine() != null ? nutrition.getCholine() : 0.0;
                
                // Add minerals to totals
                totalCalcium += nutrition.getCalcium() != null ? nutrition.getCalcium() : 0.0;
                totalIron += nutrition.getIron() != null ? nutrition.getIron() : 0.0;
                totalMagnesium += nutrition.getMagnesium() != null ? nutrition.getMagnesium() : 0.0;
                totalPhosphorus += nutrition.getPhosphorus() != null ? nutrition.getPhosphorus() : 0.0;
                totalPotassium += nutrition.getPotassium() != null ? nutrition.getPotassium() : 0.0;
                totalZinc += nutrition.getZinc() != null ? nutrition.getZinc() : 0.0;
                totalCopper += nutrition.getCopper() != null ? nutrition.getCopper() : 0.0;
                totalManganese += nutrition.getManganese() != null ? nutrition.getManganese() : 0.0;
                totalSelenium += nutrition.getSelenium() != null ? nutrition.getSelenium() : 0.0;
                totalChromium += nutrition.getChromium() != null ? nutrition.getChromium() : 0.0;
                totalMolybdenum += nutrition.getMolybdenum() != null ? nutrition.getMolybdenum() : 0.0;
                totalIodine += nutrition.getIodine() != null ? nutrition.getIodine() : 0.0;
                totalFluoride += nutrition.getFluoride() != null ? nutrition.getFluoride() : 0.0;
                
                if (combinedDescription.length() > 0) {
                    combinedDescription.append(" + ");
                }
                combinedDescription.append(fullDescription);
            }
            
            // Set combined meal data
            meal.setFoodItems(foodItems);
            meal.setFoodDescription(combinedDescription.toString());
            meal.setFoodName("Mixed Meal");
            
            // Set total nutrition data
            setMealNutrition(meal, totalCalories, totalProtein, totalCarbohydrates, totalFat, totalFiber, 
                           totalSugar, totalSodium, totalWater, totalVitaminA, totalVitaminC, totalVitaminD, 
                           totalVitaminE, totalVitaminK, totalThiamin, totalRiboflavin, totalNiacin, 
                           totalVitaminB6, totalFolate, totalVitaminB12, totalBiotin, totalPantothenicAcid, 
                           totalCholine, totalCalcium, totalIron, totalMagnesium, totalPhosphorus, 
                           totalPotassium, totalZinc, totalCopper, totalManganese, totalSelenium, 
                           totalChromium, totalMolybdenum, totalIodine, totalFluoride);
            
        } else {
            // Single food (backward compatibility)
            NutritionResponse nutrition = aiNutritionService.analyzeNutrition(request.getFoodDescription());
            
            meal.setFoodDescription(request.getFoodDescription());
            meal.setQuantity(request.getQuantity());
            meal.setUnit(request.getUnit());
            meal.setFoodName(nutrition.getFoodName());
            
            // Set nutrition data
            setMealNutrition(meal, nutrition.getCalories(), nutrition.getProtein(), nutrition.getCarbohydrates(), 
                           nutrition.getFat(), nutrition.getFiber(), nutrition.getSugar(), nutrition.getSodium(), 
                           nutrition.getWater(), nutrition.getVitaminA(), nutrition.getVitaminC(), nutrition.getVitaminD(), 
                           nutrition.getVitaminE(), nutrition.getVitaminK(), nutrition.getThiamin(), nutrition.getRiboflavin(), 
                           nutrition.getNiacin(), nutrition.getVitaminB6(), nutrition.getFolate(), nutrition.getVitaminB12(), 
                           nutrition.getBiotin(), nutrition.getPantothenicAcid(), nutrition.getCholine(), 
                           nutrition.getCalcium(), nutrition.getIron(), nutrition.getMagnesium(), nutrition.getPhosphorus(), 
                           nutrition.getPotassium(), nutrition.getZinc(), nutrition.getCopper(), nutrition.getManganese(), 
                           nutrition.getSelenium(), nutrition.getChromium(), nutrition.getMolybdenum(), 
                           nutrition.getIodine(), nutrition.getFluoride());
            
            meal.setAdditionalNutrients(nutrition.getAdditionalNutrients());
        }
        
        return mealRepository.save(meal);
    }
    
    public List<Meal> getMealsByDate(String userId, LocalDate date) {
        return mealRepository.findByUserIdAndDateOrderByCreatedAtDesc(userId, date);
    }
    
    public List<Meal> getMealsByDateRange(String userId, LocalDate startDate, LocalDate endDate) {
        return mealRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }
    
    public List<Meal> getMealsByMealType(String userId, LocalDate date, String mealType) {
        return mealRepository.findByUserIdAndDateAndMealTypeOrderByCreatedAtDesc(userId, date, mealType);
    }
    
    public DailyNutritionStats getDailyNutritionStats(String userId, LocalDate date) {
        List<Meal> meals = getMealsByDate(userId, date);
        
        DailyNutritionStats stats = new DailyNutritionStats();
        stats.setDate(date);
        
        // Calculate totals
        double totalCalories = meals.stream().mapToDouble(Meal::getCalories).sum();
        double totalProtein = meals.stream().mapToDouble(Meal::getProtein).sum();
        double totalCarbohydrates = meals.stream().mapToDouble(Meal::getCarbohydrates).sum();
        double totalFat = meals.stream().mapToDouble(Meal::getFat).sum();
        double totalFiber = meals.stream().mapToDouble(Meal::getFiber).sum();
        double totalSugar = meals.stream().mapToDouble(Meal::getSugar).sum();
        double totalSodium = meals.stream().mapToDouble(Meal::getSodium).sum();
        
        stats.setTotalCalories(totalCalories);
        stats.setTotalProtein(totalProtein);
        stats.setTotalCarbohydrates(totalCarbohydrates);
        stats.setTotalFat(totalFat);
        stats.setTotalFiber(totalFiber);
        stats.setTotalSugar(totalSugar);
        stats.setTotalSodium(totalSodium);
        
        // Calculate calories by meal type
        Map<String, Double> caloriesByMealType = meals.stream()
            .collect(Collectors.groupingBy(
                Meal::getMealType,
                Collectors.summingDouble(Meal::getCalories)
            ));
        stats.setCaloriesByMealType(caloriesByMealType);
        
        // Calculate top foods
        List<DailyNutritionStats.FoodSummary> topFoods = meals.stream()
            .collect(Collectors.groupingBy(
                Meal::getFoodName,
                Collectors.summingDouble(Meal::getCalories)
            ))
            .entrySet().stream()
            .map(entry -> {
                DailyNutritionStats.FoodSummary summary = new DailyNutritionStats.FoodSummary();
                summary.setFoodName(entry.getKey());
                summary.setTotalCalories(entry.getValue());
                summary.setMealCount((int) meals.stream()
                    .filter(m -> m.getFoodName().equals(entry.getKey()))
                    .count());
                return summary;
            })
            .sorted((a, b) -> b.getTotalCalories().compareTo(a.getTotalCalories()))
            .limit(5)
            .collect(Collectors.toList());
        stats.setTopFoods(topFoods);
        
        // Set default goals (can be customized by user)
        DailyNutritionStats.NutritionGoals goals = new DailyNutritionStats.NutritionGoals();
        goals.setTargetCalories(2000.0);
        goals.setTargetProtein(150.0);
        goals.setTargetCarbohydrates(250.0);
        goals.setTargetFat(65.0);
        goals.setTargetFiber(25.0);
        stats.setGoals(goals);
        
        // Calculate progress percentages
        Map<String, Double> progress = new HashMap<>();
        progress.put("calories", (totalCalories / goals.getTargetCalories()) * 100);
        progress.put("protein", (totalProtein / goals.getTargetProtein()) * 100);
        progress.put("carbohydrates", (totalCarbohydrates / goals.getTargetCarbohydrates()) * 100);
        progress.put("fat", (totalFat / goals.getTargetFat()) * 100);
        progress.put("fiber", (totalFiber / goals.getTargetFiber()) * 100);
        stats.setProgressPercentages(progress);
        
        return stats;
    }
    
    public void deleteMeal(String id, String userId) {
        mealRepository.deleteByIdAndUserId(id, userId);
    }
    
    public Meal updateMeal(String id, String userId, MealRequest request) {
        Meal meal = mealRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Meal not found"));
        
        if (!meal.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Re-analyze nutrition if food description changed
        if (!meal.getFoodDescription().equals(request.getFoodDescription())) {
            NutritionResponse nutrition = aiNutritionService.analyzeNutrition(request.getFoodDescription());
            
            meal.setFoodName(nutrition.getFoodName());
            meal.setCalories(nutrition.getCalories());
            meal.setProtein(nutrition.getProtein());
            meal.setCarbohydrates(nutrition.getCarbohydrates());
            meal.setFat(nutrition.getFat());
            meal.setFiber(nutrition.getFiber());
            meal.setSugar(nutrition.getSugar());
            meal.setSodium(nutrition.getSodium());
            meal.setAdditionalNutrients(nutrition.getAdditionalNutrients());
        }
        
        meal.setMealType(request.getMealType());
        meal.setFoodDescription(request.getFoodDescription());
        meal.setQuantity(request.getQuantity());
        meal.setUnit(request.getUnit());
        meal.setDate(request.getDate());
        
        return mealRepository.save(meal);
    }
    
    public List<Meal> getAllMeals(String userId) {
        return mealRepository.findByUserIdOrderByDateDesc(userId);
    }
    
    private void setFoodItemNutrition(FoodItem foodItem, NutritionResponse nutrition) {
        foodItem.setCalories(nutrition.getCalories());
        foodItem.setProtein(nutrition.getProtein());
        foodItem.setCarbohydrates(nutrition.getCarbohydrates());
        foodItem.setFat(nutrition.getFat());
        foodItem.setFiber(nutrition.getFiber());
        foodItem.setSugar(nutrition.getSugar());
        foodItem.setSodium(nutrition.getSodium());
        foodItem.setWater(nutrition.getWater());
        
        // Vitamins
        foodItem.setVitaminA(nutrition.getVitaminA());
        foodItem.setVitaminC(nutrition.getVitaminC());
        foodItem.setVitaminD(nutrition.getVitaminD());
        foodItem.setVitaminE(nutrition.getVitaminE());
        foodItem.setVitaminK(nutrition.getVitaminK());
        foodItem.setThiamin(nutrition.getThiamin());
        foodItem.setRiboflavin(nutrition.getRiboflavin());
        foodItem.setNiacin(nutrition.getNiacin());
        foodItem.setVitaminB6(nutrition.getVitaminB6());
        foodItem.setFolate(nutrition.getFolate());
        foodItem.setVitaminB12(nutrition.getVitaminB12());
        foodItem.setBiotin(nutrition.getBiotin());
        foodItem.setPantothenicAcid(nutrition.getPantothenicAcid());
        foodItem.setCholine(nutrition.getCholine());
        
        // Minerals
        foodItem.setCalcium(nutrition.getCalcium());
        foodItem.setIron(nutrition.getIron());
        foodItem.setMagnesium(nutrition.getMagnesium());
        foodItem.setPhosphorus(nutrition.getPhosphorus());
        foodItem.setPotassium(nutrition.getPotassium());
        foodItem.setZinc(nutrition.getZinc());
        foodItem.setCopper(nutrition.getCopper());
        foodItem.setManganese(nutrition.getManganese());
        foodItem.setSelenium(nutrition.getSelenium());
        foodItem.setChromium(nutrition.getChromium());
        foodItem.setMolybdenum(nutrition.getMolybdenum());
        foodItem.setIodine(nutrition.getIodine());
        foodItem.setFluoride(nutrition.getFluoride());
        
        foodItem.setAdditionalNutrients(nutrition.getAdditionalNutrients());
    }
    
    private void setMealNutrition(Meal meal, Double calories, Double protein, Double carbohydrates, Double fat, 
                                 Double fiber, Double sugar, Double sodium, Double water, Double vitaminA, 
                                 Double vitaminC, Double vitaminD, Double vitaminE, Double vitaminK, Double thiamin, 
                                 Double riboflavin, Double niacin, Double vitaminB6, Double folate, Double vitaminB12, 
                                 Double biotin, Double pantothenicAcid, Double choline, Double calcium, Double iron, 
                                 Double magnesium, Double phosphorus, Double potassium, Double zinc, Double copper, 
                                 Double manganese, Double selenium, Double chromium, Double molybdenum, Double iodine, 
                                 Double fluoride) {
        meal.setCalories(calories);
        meal.setProtein(protein);
        meal.setCarbohydrates(carbohydrates);
        meal.setFat(fat);
        meal.setFiber(fiber);
        meal.setSugar(sugar);
        meal.setSodium(sodium);
        meal.setWater(water);
        
        // Vitamins
        meal.setVitaminA(vitaminA);
        meal.setVitaminC(vitaminC);
        meal.setVitaminD(vitaminD);
        meal.setVitaminE(vitaminE);
        meal.setVitaminK(vitaminK);
        meal.setThiamin(thiamin);
        meal.setRiboflavin(riboflavin);
        meal.setNiacin(niacin);
        meal.setVitaminB6(vitaminB6);
        meal.setFolate(folate);
        meal.setVitaminB12(vitaminB12);
        meal.setBiotin(biotin);
        meal.setPantothenicAcid(pantothenicAcid);
        meal.setCholine(choline);
        
        // Minerals
        meal.setCalcium(calcium);
        meal.setIron(iron);
        meal.setMagnesium(magnesium);
        meal.setPhosphorus(phosphorus);
        meal.setPotassium(potassium);
        meal.setZinc(zinc);
        meal.setCopper(copper);
        meal.setManganese(manganese);
        meal.setSelenium(selenium);
        meal.setChromium(chromium);
        meal.setMolybdenum(molybdenum);
        meal.setIodine(iodine);
        meal.setFluoride(fluoride);
    }
}
