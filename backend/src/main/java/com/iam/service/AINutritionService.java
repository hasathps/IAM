package com.iam.service;

import com.iam.dto.NutritionResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AINutritionService {
    
    @Value("${ai.api.provider:huggingface}")
    private String aiProvider;
    
    @Value("${ai.api.key:}")
    private String apiKey;
    
    @Value("${ai.api.url:https://api-inference.huggingface.co/models/microsoft/DialoGPT-medium}")
    private String apiUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public NutritionResponse analyzeNutrition(String foodDescription) {
        System.out.println("🤖 AI Analysis Request: " + foodDescription);
        System.out.println("🔧 Using AI Provider: " + aiProvider);
        
        try {
            switch (aiProvider.toLowerCase()) {
                case "huggingface":
                    System.out.println("🚀 Calling Hugging Face AI...");
                    return analyzeWithHuggingFace(foodDescription);
                case "openai":
                    System.out.println("🚀 Calling OpenAI GPT-3.5...");
                    return analyzeWithOpenAI(foodDescription);
                case "gemini":
                    System.out.println("🚀 Calling Google Gemini...");
                    return analyzeWithGemini(foodDescription);
                default:
                    System.out.println("⚠️ Unknown AI provider, using fallback");
                    return analyzeWithFallback(foodDescription);
            }
        } catch (Exception e) {
            System.out.println("❌ AI Error: " + e.getMessage());
            System.out.println("🛡️ Falling back to local database...");
            // Fallback to local nutrition database
            return analyzeWithFallback(foodDescription);
        }
    }
    
    private NutritionResponse analyzeWithHuggingFace(String foodDescription) {
        // Using Hugging Face's free inference API
        String prompt = createNutritionPrompt(foodDescription);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (!apiKey.isEmpty()) {
            headers.setBearerAuth(apiKey);
        }
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("inputs", prompt);
        requestBody.put("parameters", Map.of(
            "max_length", 500,
            "temperature", 0.3,
            "return_full_text", false
        ));
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                "https://api-inference.huggingface.co/models/microsoft/DialoGPT-medium",
                request,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return parseAIResponse(response.getBody(), foodDescription);
            }
        } catch (Exception e) {
            System.err.println("Hugging Face API error: " + e.getMessage());
        }
        
        return analyzeWithFallback(foodDescription);
    }
    
    private NutritionResponse analyzeWithOpenAI(String foodDescription) {
        String prompt = createNutritionPrompt(foodDescription);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-3.5-turbo");
        requestBody.put("messages", new Object[]{
            Map.of("role", "user", "content", prompt)
        });
        requestBody.put("max_tokens", 300);
        requestBody.put("temperature", 0.3);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                "https://api.openai.com/v1/chat/completions",
                request,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return parseOpenAIResponse(response.getBody(), foodDescription);
            }
        } catch (Exception e) {
            System.err.println("OpenAI API error: " + e.getMessage());
        }
        
        return analyzeWithFallback(foodDescription);
    }
    
    private NutritionResponse analyzeWithGemini(String foodDescription) {
        // Google Gemini API implementation
        String prompt = createNutritionPrompt(foodDescription);
        System.out.println("📝 Gemini Prompt: " + prompt);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", new Object[]{
            Map.of("parts", new Object[]{
                Map.of("text", prompt)
            })
        });
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;
            System.out.println("🌐 Calling Gemini API: " + url);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            System.out.println("📊 Gemini Response Status: " + response.getStatusCode());
            System.out.println("📄 Gemini Response Body: " + response.getBody());
            
            if (response.getStatusCode() == HttpStatus.OK) {
                NutritionResponse result = parseGeminiResponse(response.getBody(), foodDescription);
                System.out.println("✅ Gemini Analysis Complete: " + result.getFoodName());
                return result;
            } else {
                System.out.println("❌ Gemini API returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("❌ Gemini API error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("🛡️ Falling back to local database for: " + foodDescription);
        return analyzeWithFallback(foodDescription);
    }
    
    private String createNutritionPrompt(String foodDescription) {
        return String.format(
            "Analyze the comprehensive nutritional content of this food: '%s'. " +
            "Provide detailed nutrition information in JSON format with all values per 100g: " +
            "{\"foodName\": \"extracted food name\", " +
            "\"calories\": number, \"protein\": grams, \"carbohydrates\": grams, \"fat\": grams, " +
            "\"fiber\": grams, \"sugar\": grams, \"sodium\": mg, \"water\": ml, " +
            "\"vitaminA\": mcg, \"vitaminC\": mg, \"vitaminD\": mcg, \"vitaminE\": mg, \"vitaminK\": mcg, " +
            "\"thiamin\": mg, \"riboflavin\": mg, \"niacin\": mg, \"vitaminB6\": mg, \"folate\": mcg, " +
            "\"vitaminB12\": mcg, \"biotin\": mcg, \"pantothenicAcid\": mg, \"choline\": mg, " +
            "\"calcium\": mg, \"iron\": mg, \"magnesium\": mg, \"phosphorus\": mg, \"potassium\": mg, " +
            "\"zinc\": mg, \"copper\": mg, \"manganese\": mg, \"selenium\": mcg, \"chromium\": mcg, " +
            "\"molybdenum\": mcg, \"iodine\": mcg, \"fluoride\": mg, " +
            "\"confidence\": \"high/medium/low\"}. " +
            "If the food description includes quantity (like '100g'), calculate the actual values for that quantity. " +
            "Use 0 for nutrients not present or unknown.",
            foodDescription
        );
    }
    
    private NutritionResponse parseAIResponse(String responseBody, String originalDescription) {
        try {
            // Parse the AI response and extract nutrition data
            // This is a simplified parser - you might need to adjust based on actual AI response format
            JsonNode response = objectMapper.readTree(responseBody);
            
            // Extract the generated text from the response
            String generatedText = "";
            if (response.isArray() && response.size() > 0) {
                generatedText = response.get(0).get("generated_text").asText();
            } else if (response.has("choices")) {
                generatedText = response.get("choices").get(0).get("message").get("content").asText();
            }
            
            // Try to extract JSON from the generated text
            return parseNutritionFromText(generatedText, originalDescription);
            
        } catch (Exception e) {
            System.err.println("Error parsing AI response: " + e.getMessage());
            return analyzeWithFallback(originalDescription);
        }
    }
    
    private NutritionResponse parseOpenAIResponse(String responseBody, String originalDescription) {
        try {
            JsonNode response = objectMapper.readTree(responseBody);
            String content = response.get("choices").get(0).get("message").get("content").asText();
            return parseNutritionFromText(content, originalDescription);
        } catch (Exception e) {
            System.err.println("Error parsing OpenAI response: " + e.getMessage());
            return analyzeWithFallback(originalDescription);
        }
    }
    
    private NutritionResponse parseGeminiResponse(String responseBody, String originalDescription) {
        try {
            System.out.println("🔍 Parsing Gemini response...");
            JsonNode response = objectMapper.readTree(responseBody);
            
            // Check if response has candidates
            if (!response.has("candidates") || response.get("candidates").size() == 0) {
                System.out.println("❌ No candidates in Gemini response");
                return analyzeWithFallback(originalDescription);
            }
            
            JsonNode candidate = response.get("candidates").get(0);
            if (!candidate.has("content") || !candidate.get("content").has("parts")) {
                System.out.println("❌ Invalid candidate structure in Gemini response");
                return analyzeWithFallback(originalDescription);
            }
            
            String content = candidate.get("content").get("parts").get(0).get("text").asText();
            System.out.println("📝 Extracted Gemini content: " + content);
            
            return parseNutritionFromText(content, originalDescription);
        } catch (Exception e) {
            System.err.println("❌ Error parsing Gemini response: " + e.getMessage());
            e.printStackTrace();
            return analyzeWithFallback(originalDescription);
        }
    }
    
    private NutritionResponse parseNutritionFromText(String text, String originalDescription) {
        try {
            System.out.println("🔍 Parsing nutrition from AI text...");
            // Try to extract JSON from the text
            int jsonStart = text.indexOf("{");
            int jsonEnd = text.lastIndexOf("}") + 1;
            
            if (jsonStart != -1 && jsonEnd > jsonStart) {
                String jsonText = text.substring(jsonStart, jsonEnd);
                System.out.println("📄 Extracted JSON: " + jsonText);
                
                JsonNode nutritionData = objectMapper.readTree(jsonText);
                
                NutritionResponse response = new NutritionResponse();
                response.setFoodName(nutritionData.get("foodName").asText());
                response.setCalories(nutritionData.get("calories").asDouble());
                response.setProtein(nutritionData.get("protein").asDouble());
                response.setCarbohydrates(nutritionData.get("carbohydrates").asDouble());
                response.setFat(nutritionData.get("fat").asDouble());
                response.setFiber(nutritionData.get("fiber").asDouble());
                response.setSugar(nutritionData.get("sugar").asDouble());
                response.setSodium(nutritionData.get("sodium").asDouble());
                response.setWater(nutritionData.has("water") ? nutritionData.get("water").asDouble() : 0.0);
                
                // Vitamins
                response.setVitaminA(nutritionData.has("vitaminA") ? nutritionData.get("vitaminA").asDouble() : 0.0);
                response.setVitaminC(nutritionData.has("vitaminC") ? nutritionData.get("vitaminC").asDouble() : 0.0);
                response.setVitaminD(nutritionData.has("vitaminD") ? nutritionData.get("vitaminD").asDouble() : 0.0);
                response.setVitaminE(nutritionData.has("vitaminE") ? nutritionData.get("vitaminE").asDouble() : 0.0);
                response.setVitaminK(nutritionData.has("vitaminK") ? nutritionData.get("vitaminK").asDouble() : 0.0);
                response.setThiamin(nutritionData.has("thiamin") ? nutritionData.get("thiamin").asDouble() : 0.0);
                response.setRiboflavin(nutritionData.has("riboflavin") ? nutritionData.get("riboflavin").asDouble() : 0.0);
                response.setNiacin(nutritionData.has("niacin") ? nutritionData.get("niacin").asDouble() : 0.0);
                response.setVitaminB6(nutritionData.has("vitaminB6") ? nutritionData.get("vitaminB6").asDouble() : 0.0);
                response.setFolate(nutritionData.has("folate") ? nutritionData.get("folate").asDouble() : 0.0);
                response.setVitaminB12(nutritionData.has("vitaminB12") ? nutritionData.get("vitaminB12").asDouble() : 0.0);
                response.setBiotin(nutritionData.has("biotin") ? nutritionData.get("biotin").asDouble() : 0.0);
                response.setPantothenicAcid(nutritionData.has("pantothenicAcid") ? nutritionData.get("pantothenicAcid").asDouble() : 0.0);
                response.setCholine(nutritionData.has("choline") ? nutritionData.get("choline").asDouble() : 0.0);
                
                // Minerals
                response.setCalcium(nutritionData.has("calcium") ? nutritionData.get("calcium").asDouble() : 0.0);
                response.setIron(nutritionData.has("iron") ? nutritionData.get("iron").asDouble() : 0.0);
                response.setMagnesium(nutritionData.has("magnesium") ? nutritionData.get("magnesium").asDouble() : 0.0);
                response.setPhosphorus(nutritionData.has("phosphorus") ? nutritionData.get("phosphorus").asDouble() : 0.0);
                response.setPotassium(nutritionData.has("potassium") ? nutritionData.get("potassium").asDouble() : 0.0);
                response.setZinc(nutritionData.has("zinc") ? nutritionData.get("zinc").asDouble() : 0.0);
                response.setCopper(nutritionData.has("copper") ? nutritionData.get("copper").asDouble() : 0.0);
                response.setManganese(nutritionData.has("manganese") ? nutritionData.get("manganese").asDouble() : 0.0);
                response.setSelenium(nutritionData.has("selenium") ? nutritionData.get("selenium").asDouble() : 0.0);
                response.setChromium(nutritionData.has("chromium") ? nutritionData.get("chromium").asDouble() : 0.0);
                response.setMolybdenum(nutritionData.has("molybdenum") ? nutritionData.get("molybdenum").asDouble() : 0.0);
                response.setIodine(nutritionData.has("iodine") ? nutritionData.get("iodine").asDouble() : 0.0);
                response.setFluoride(nutritionData.has("fluoride") ? nutritionData.get("fluoride").asDouble() : 0.0);
                
                response.setConfidence(nutritionData.has("confidence") ? nutritionData.get("confidence").asText() : "medium");
                
                System.out.println("✅ Successfully parsed AI nutrition data for: " + response.getFoodName());
                return response;
            } else {
                System.out.println("❌ No JSON found in AI response text");
            }
        } catch (Exception e) {
            System.err.println("❌ Error parsing nutrition from text: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("🛡️ Falling back to local database for: " + originalDescription);
        return analyzeWithFallback(originalDescription);
    }
    
    private NutritionResponse analyzeWithFallback(String foodDescription) {
        // Fallback to a local nutrition database or hardcoded values
        // This ensures the system always works even if AI services are down
        
        NutritionResponse response = new NutritionResponse();
        response.setConfidence("low");
        
        // Simple keyword-based nutrition estimation
        String lowerDescription = foodDescription.toLowerCase();
        
        if (lowerDescription.contains("rice")) {
            setRiceNutrition(response);
        } else if (lowerDescription.contains("chicken")) {
            setChickenNutrition(response);
        } else if (lowerDescription.contains("apple")) {
            setAppleNutrition(response);
        } else if (lowerDescription.contains("dhal") || lowerDescription.contains("lentil")) {
            setLentilNutrition(response);
        } else if (lowerDescription.contains("milk")) {
            setMilkNutrition(response);
        } else if (lowerDescription.contains("bread")) {
            setBreadNutrition(response);
        } else if (lowerDescription.contains("green") && (lowerDescription.contains("leaf") || lowerDescription.contains("leaves"))) {
            setGreenLeavesNutrition(response);
        } else if (lowerDescription.contains("marmite")) {
            setMarmiteNutrition(response);
        } else if (lowerDescription.contains("spinach")) {
            setSpinachNutrition(response);
        } else if (lowerDescription.contains("lettuce")) {
            setLettuceNutrition(response);
        } else if (lowerDescription.contains("kale")) {
            setKaleNutrition(response);
        } else if (lowerDescription.contains("broccoli")) {
            setBroccoliNutrition(response);
        } else if (lowerDescription.contains("carrot")) {
            setCarrotNutrition(response);
        } else if (lowerDescription.contains("tomato")) {
            setTomatoNutrition(response);
        } else if (lowerDescription.contains("onion")) {
            setOnionNutrition(response);
        } else if (lowerDescription.contains("potato")) {
            setPotatoNutrition(response);
        } else if (lowerDescription.contains("fish")) {
            setFishNutrition(response);
        } else if (lowerDescription.contains("beef")) {
            setBeefNutrition(response);
        } else if (lowerDescription.contains("pork")) {
            setPorkNutrition(response);
        } else if (lowerDescription.contains("egg")) {
            setEggNutrition(response);
        } else if (lowerDescription.contains("cheese")) {
            setCheeseNutrition(response);
        } else if (lowerDescription.contains("yogurt") || lowerDescription.contains("yoghurt")) {
            setYogurtNutrition(response);
        } else if (lowerDescription.contains("banana")) {
            setBananaNutrition(response);
        } else if (lowerDescription.contains("orange")) {
            setOrangeNutrition(response);
        } else if (lowerDescription.contains("strawberry")) {
            setStrawberryNutrition(response);
        } else if (lowerDescription.contains("grape")) {
            setGrapeNutrition(response);
        } else if (lowerDescription.contains("pineapple")) {
            setPineappleNutrition(response);
        } else if (lowerDescription.contains("mango")) {
            setMangoNutrition(response);
        } else if (lowerDescription.contains("papaya")) {
            setPapayaNutrition(response);
        } else if (lowerDescription.contains("watermelon")) {
            setWatermelonNutrition(response);
        } else if (lowerDescription.contains("cucumber")) {
            setCucumberNutrition(response);
        } else if (lowerDescription.contains("pepper") || lowerDescription.contains("capsicum")) {
            setPepperNutrition(response);
        } else if (lowerDescription.contains("cabbage")) {
            setCabbageNutrition(response);
        } else if (lowerDescription.contains("cauliflower")) {
            setCauliflowerNutrition(response);
        } else if (lowerDescription.contains("asparagus")) {
            setAsparagusNutrition(response);
        } else if (lowerDescription.contains("celery")) {
            setCeleryNutrition(response);
        } else if (lowerDescription.contains("beetroot") || lowerDescription.contains("beet")) {
            setBeetrootNutrition(response);
        } else if (lowerDescription.contains("sweet potato")) {
            setSweetPotatoNutrition(response);
        } else if (lowerDescription.contains("corn") || lowerDescription.contains("maize")) {
            setCornNutrition(response);
        } else if (lowerDescription.contains("peas")) {
            setPeasNutrition(response);
        } else if (lowerDescription.contains("beans")) {
            setBeansNutrition(response);
        } else if (lowerDescription.contains("mushroom")) {
            setMushroomNutrition(response);
        } else if (lowerDescription.contains("avocado")) {
            setAvocadoNutrition(response);
        } else if (lowerDescription.contains("lemon")) {
            setLemonNutrition(response);
        } else if (lowerDescription.contains("lime")) {
            setLimeNutrition(response);
        } else if (lowerDescription.contains("grapefruit")) {
            setGrapefruitNutrition(response);
        } else if (lowerDescription.contains("peach")) {
            setPeachNutrition(response);
        } else if (lowerDescription.contains("pear")) {
            setPearNutrition(response);
        } else if (lowerDescription.contains("cherry")) {
            setCherryNutrition(response);
        } else if (lowerDescription.contains("kiwi")) {
            setKiwiNutrition(response);
        } else if (lowerDescription.contains("blueberry")) {
            setBlueberryNutrition(response);
        } else if (lowerDescription.contains("raspberry")) {
            setRaspberryNutrition(response);
        } else if (lowerDescription.contains("cranberry")) {
            setCranberryNutrition(response);
        } else if (lowerDescription.contains("apricot")) {
            setApricotNutrition(response);
        } else if (lowerDescription.contains("guava")) {
            setGuavaNutrition(response);
        } else if (lowerDescription.contains("okra")) {
            setOkraNutrition(response);
        } else if (lowerDescription.contains("eggplant") || lowerDescription.contains("aubergine")) {
            setEggplantNutrition(response);
        } else if (lowerDescription.contains("zucchini") || lowerDescription.contains("courgette")) {
            setZucchiniNutrition(response);
        } else if (lowerDescription.contains("pumpkin")) {
            setPumpkinNutrition(response);
        } else if (lowerDescription.contains("garlic")) {
            setGarlicNutrition(response);
        } else if (lowerDescription.contains("ginger")) {
            setGingerNutrition(response);
        } else if (lowerDescription.contains("arugula") || lowerDescription.contains("rocket")) {
            setArugulaNutrition(response);
        } else if (lowerDescription.contains("bok choy") || lowerDescription.contains("pak choi")) {
            setBokChoyNutrition(response);
        } else if (lowerDescription.contains("romaine lettuce")) {
            setRomaineLettuceNutrition(response);
        } else {
            // Generic food estimation
            setGenericNutrition(response);
        }
        
        // Adjust for quantity if specified
        adjustForQuantity(response, foodDescription);
        
        return response;
    }
    
    private void setRiceNutrition(NutritionResponse response) {
        response.setFoodName("Rice");
        response.setCalories(130.0);
        response.setProtein(2.7);
        response.setCarbohydrates(28.0);
        response.setFat(0.3);
        response.setFiber(0.4);
        response.setSugar(0.1);
        response.setSodium(5.0);
        response.setWater(12.0);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(1.3);
        response.setVitaminB6(0.1);
        response.setFolate(4.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.4);
        response.setCholine(5.8);
        
        // Minerals
        response.setCalcium(10.0);
        response.setIron(0.8);
        response.setMagnesium(12.0);
        response.setPhosphorus(43.0);
        response.setPotassium(35.0);
        response.setZinc(0.4);
        response.setCopper(0.1);
        response.setManganese(0.5);
        response.setSelenium(7.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setChickenNutrition(NutritionResponse response) {
        response.setFoodName("Chicken");
        response.setCalories(165.0);
        response.setProtein(31.0);
        response.setCarbohydrates(0.0);
        response.setFat(3.6);
        response.setFiber(0.0);
        response.setSugar(0.0);
        response.setSodium(74.0);
        response.setWater(65.0);
        
        // Vitamins
        response.setVitaminA(7.0);
        response.setVitaminC(1.6);
        response.setVitaminD(0.1);
        response.setVitaminE(0.3);
        response.setVitaminK(0.4);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(7.7);
        response.setVitaminB6(0.4);
        response.setFolate(4.0);
        response.setVitaminB12(0.3);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.7);
        response.setCholine(65.0);
        
        // Minerals
        response.setCalcium(11.0);
        response.setIron(0.9);
        response.setMagnesium(20.0);
        response.setPhosphorus(196.0);
        response.setPotassium(256.0);
        response.setZinc(1.0);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(14.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setAppleNutrition(NutritionResponse response) {
        response.setFoodName("Apple");
        response.setCalories(52.0);
        response.setProtein(0.3);
        response.setCarbohydrates(14.0);
        response.setFat(0.2);
        response.setFiber(2.4);
        response.setSugar(10.4);
        response.setSodium(1.0);
        response.setWater(86.0);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(4.6);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(2.2);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.1);
        response.setVitaminB6(0.0);
        response.setFolate(3.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(3.4);
        
        // Minerals
        response.setCalcium(6.0);
        response.setIron(0.1);
        response.setMagnesium(5.0);
        response.setPhosphorus(11.0);
        response.setPotassium(107.0);
        response.setZinc(0.0);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setLentilNutrition(NutritionResponse response) {
        response.setFoodName("Lentils");
        response.setCalories(116.0);
        response.setProtein(9.0);
        response.setCarbohydrates(20.0);
        response.setFat(0.4);
        response.setFiber(7.9);
        response.setSugar(1.8);
        response.setSodium(2.0);
        response.setWater(11.0);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(1.5);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(1.7);
        response.setThiamin(0.2);
        response.setRiboflavin(0.1);
        response.setNiacin(1.1);
        response.setVitaminB6(0.2);
        response.setFolate(181.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.6);
        response.setCholine(32.7);
        
        // Minerals
        response.setCalcium(19.0);
        response.setIron(3.3);
        response.setMagnesium(36.0);
        response.setPhosphorus(180.0);
        response.setPotassium(369.0);
        response.setZinc(1.3);
        response.setCopper(0.3);
        response.setManganese(0.5);
        response.setSelenium(2.8);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setMilkNutrition(NutritionResponse response) {
        response.setFoodName("Milk");
        response.setCalories(42.0);
        response.setProtein(3.4);
        response.setCarbohydrates(5.0);
        response.setFat(1.0);
        response.setFiber(0.0);
        response.setSugar(5.0);
        response.setSodium(44.0);
        response.setWater(88.0);
        
        // Vitamins
        response.setVitaminA(46.0);
        response.setVitaminC(0.0);
        response.setVitaminD(1.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.1);
        response.setThiamin(0.0);
        response.setRiboflavin(0.2);
        response.setNiacin(0.1);
        response.setVitaminB6(0.0);
        response.setFolate(5.0);
        response.setVitaminB12(0.4);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.4);
        response.setCholine(14.2);
        
        // Minerals
        response.setCalcium(113.0);
        response.setIron(0.0);
        response.setMagnesium(10.0);
        response.setPhosphorus(84.0);
        response.setPotassium(132.0);
        response.setZinc(0.4);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(3.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBreadNutrition(NutritionResponse response) {
        response.setFoodName("Bread");
        response.setCalories(265.0);
        response.setProtein(9.0);
        response.setCarbohydrates(49.0);
        response.setFat(3.2);
        response.setFiber(2.7);
        response.setSugar(6.0);
        response.setSodium(491.0);
        response.setWater(36.0);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(0.2);
        response.setThiamin(0.5);
        response.setRiboflavin(0.3);
        response.setNiacin(4.0);
        response.setVitaminB6(0.1);
        response.setFolate(111.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(18.0);
        
        // Minerals
        response.setCalcium(103.0);
        response.setIron(3.6);
        response.setMagnesium(23.0);
        response.setPhosphorus(98.0);
        response.setPotassium(115.0);
        response.setZinc(0.7);
        response.setCopper(0.1);
        response.setManganese(0.5);
        response.setSelenium(20.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGenericNutrition(NutritionResponse response) {
        response.setFoodName("Unknown Food");
        response.setCalories(100.0);
        response.setProtein(5.0);
        response.setCarbohydrates(15.0);
        response.setFat(3.0);
        response.setFiber(2.0);
        response.setSugar(5.0);
        response.setSodium(50.0);
        response.setWater(75.0);
        
        // Set all micronutrients to 0 for unknown foods
        response.setVitaminA(0.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.0);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.0);
        response.setVitaminB6(0.0);
        response.setFolate(0.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.0);
        response.setCholine(0.0);
        
        response.setCalcium(0.0);
        response.setIron(0.0);
        response.setMagnesium(0.0);
        response.setPhosphorus(0.0);
        response.setPotassium(0.0);
        response.setZinc(0.0);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void adjustForQuantity(NutritionResponse response, String foodDescription) {
        // Extract quantity from description (e.g., "100g", "2 cups", "1 piece")
        String[] parts = foodDescription.toLowerCase().split("\\s+");
        
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].matches("\\d+(\\.\\d+)?")) {
                double quantity = Double.parseDouble(parts[i]);
                
                if (i + 1 < parts.length) {
                    String unit = parts[i + 1];
                    
                    // Convert to 100g equivalent
                    double multiplier = 1.0;
                    
                    if (unit.contains("g") || unit.contains("gram")) {
                        multiplier = quantity / 100.0;
                    } else if (unit.contains("kg") || unit.contains("kilogram")) {
                        multiplier = (quantity * 1000) / 100.0;
                    } else if (unit.contains("cup")) {
                        multiplier = (quantity * 240) / 100.0; // Approximate cup to grams
                    } else if (unit.contains("piece") || unit.contains("item")) {
                        multiplier = (quantity * 150) / 100.0; // Approximate piece to grams
                    }
                    
                    // Apply multiplier to all nutritional values
                    response.setCalories(response.getCalories() * multiplier);
                    response.setProtein(response.getProtein() * multiplier);
                    response.setCarbohydrates(response.getCarbohydrates() * multiplier);
                    response.setFat(response.getFat() * multiplier);
                    response.setFiber(response.getFiber() * multiplier);
                    response.setSugar(response.getSugar() * multiplier);
                    response.setSodium(response.getSodium() * multiplier);
                    response.setWater(response.getWater() * multiplier);
                    
                    // Vitamins
                    response.setVitaminA(response.getVitaminA() * multiplier);
                    response.setVitaminC(response.getVitaminC() * multiplier);
                    response.setVitaminD(response.getVitaminD() * multiplier);
                    response.setVitaminE(response.getVitaminE() * multiplier);
                    response.setVitaminK(response.getVitaminK() * multiplier);
                    response.setThiamin(response.getThiamin() * multiplier);
                    response.setRiboflavin(response.getRiboflavin() * multiplier);
                    response.setNiacin(response.getNiacin() * multiplier);
                    response.setVitaminB6(response.getVitaminB6() * multiplier);
                    response.setFolate(response.getFolate() * multiplier);
                    response.setVitaminB12(response.getVitaminB12() * multiplier);
                    response.setBiotin(response.getBiotin() * multiplier);
                    response.setPantothenicAcid(response.getPantothenicAcid() * multiplier);
                    response.setCholine(response.getCholine() * multiplier);
                    
                    // Minerals
                    response.setCalcium(response.getCalcium() * multiplier);
                    response.setIron(response.getIron() * multiplier);
                    response.setMagnesium(response.getMagnesium() * multiplier);
                    response.setPhosphorus(response.getPhosphorus() * multiplier);
                    response.setPotassium(response.getPotassium() * multiplier);
                    response.setZinc(response.getZinc() * multiplier);
                    response.setCopper(response.getCopper() * multiplier);
                    response.setManganese(response.getManganese() * multiplier);
                    response.setSelenium(response.getSelenium() * multiplier);
                    response.setChromium(response.getChromium() * multiplier);
                    response.setMolybdenum(response.getMolybdenum() * multiplier);
                    response.setIodine(response.getIodine() * multiplier);
                    response.setFluoride(response.getFluoride() * multiplier);
                }
                break;
            }
        }
    }
    
    private void setGreenLeavesNutrition(NutritionResponse response) {
        response.setFoodName("Green Leaves");
        response.setCalories(25.0);
        response.setProtein(2.5);
        response.setCarbohydrates(4.0);
        response.setFat(0.4);
        response.setFiber(2.2);
        response.setSugar(0.4);
        response.setSodium(79.0);
        response.setWater(91.4);
        
        // Vitamins - Green leaves are rich in vitamins
        response.setVitaminA(469.0); // High in Vitamin A
        response.setVitaminC(28.1); // Good source of Vitamin C
        response.setVitaminD(0.0);
        response.setVitaminE(2.0);
        response.setVitaminK(483.0); // Very high in Vitamin K
        response.setThiamin(0.1);
        response.setRiboflavin(0.2);
        response.setNiacin(0.9);
        response.setVitaminB6(0.2);
        response.setFolate(194.0); // High in Folate
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(19.3);
        
        // Minerals
        response.setCalcium(99.0); // Good source of Calcium
        response.setIron(2.7); // High in Iron
        response.setMagnesium(79.0);
        response.setPhosphorus(49.0);
        response.setPotassium(558.0); // High in Potassium
        response.setZinc(0.5);
        response.setCopper(0.1);
        response.setManganese(0.9);
        response.setSelenium(1.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setMarmiteNutrition(NutritionResponse response) {
        response.setFoodName("Marmite");
        response.setCalories(221.0);
        response.setProtein(38.0); // Very high in protein
        response.setCarbohydrates(31.0);
        response.setFat(0.5);
        response.setFiber(0.0);
        response.setSugar(0.0);
        response.setSodium(3270.0); // Very high in sodium
        response.setWater(25.0);
        
        // Vitamins - Marmite is rich in B vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.0);
        response.setThiamin(0.5); // Good source of B1
        response.setRiboflavin(1.6); // Very high in B2
        response.setNiacin(50.0); // Extremely high in B3
        response.setVitaminB6(0.5);
        response.setFolate(150.0); // High in Folate
        response.setVitaminB12(0.0); // Note: Some marmite has B12
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.0);
        response.setCholine(0.0);
        
        // Minerals
        response.setCalcium(50.0);
        response.setIron(4.9); // Good source of Iron
        response.setMagnesium(50.0);
        response.setPhosphorus(200.0);
        response.setPotassium(200.0);
        response.setZinc(0.5);
        response.setCopper(0.2);
        response.setManganese(0.0);
        response.setSelenium(0.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setSpinachNutrition(NutritionResponse response) {
        response.setFoodName("Spinach");
        response.setCalories(23.0);
        response.setProtein(2.9);
        response.setCarbohydrates(3.6);
        response.setFat(0.4);
        response.setFiber(2.2);
        response.setSugar(0.4);
        response.setSodium(79.0);
        response.setWater(91.4);
        
        // Vitamins
        response.setVitaminA(469.0);
        response.setVitaminC(28.1);
        response.setVitaminD(0.0);
        response.setVitaminE(2.0);
        response.setVitaminK(483.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.2);
        response.setNiacin(0.9);
        response.setVitaminB6(0.2);
        response.setFolate(194.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(19.3);
        
        // Minerals
        response.setCalcium(99.0);
        response.setIron(2.7);
        response.setMagnesium(79.0);
        response.setPhosphorus(49.0);
        response.setPotassium(558.0);
        response.setZinc(0.5);
        response.setCopper(0.1);
        response.setManganese(0.9);
        response.setSelenium(1.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setLettuceNutrition(NutritionResponse response) {
        response.setFoodName("Lettuce");
        response.setCalories(15.0);
        response.setProtein(1.4);
        response.setCarbohydrates(2.9);
        response.setFat(0.2);
        response.setFiber(1.3);
        response.setSugar(0.8);
        response.setSodium(28.0);
        response.setWater(95.0);
        
        // Vitamins
        response.setVitaminA(166.0);
        response.setVitaminC(9.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(102.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(0.4);
        response.setVitaminB6(0.1);
        response.setFolate(38.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(5.4);
        
        // Minerals
        response.setCalcium(36.0);
        response.setIron(0.9);
        response.setMagnesium(13.0);
        response.setPhosphorus(29.0);
        response.setPotassium(194.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.3);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setKaleNutrition(NutritionResponse response) {
        response.setFoodName("Kale");
        response.setCalories(49.0);
        response.setProtein(4.3);
        response.setCarbohydrates(8.8);
        response.setFat(0.9);
        response.setFiber(2.0);
        response.setSugar(2.3);
        response.setSodium(38.0);
        response.setWater(84.0);
        
        // Vitamins
        response.setVitaminA(681.0);
        response.setVitaminC(120.0);
        response.setVitaminD(0.0);
        response.setVitaminE(1.5);
        response.setVitaminK(704.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(1.0);
        response.setVitaminB6(0.3);
        response.setFolate(29.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(0.4);
        
        // Minerals
        response.setCalcium(150.0);
        response.setIron(1.5);
        response.setMagnesium(47.0);
        response.setPhosphorus(92.0);
        response.setPotassium(491.0);
        response.setZinc(0.6);
        response.setCopper(0.1);
        response.setManganese(0.7);
        response.setSelenium(0.9);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBroccoliNutrition(NutritionResponse response) {
        response.setFoodName("Broccoli");
        response.setCalories(34.0);
        response.setProtein(2.8);
        response.setCarbohydrates(7.0);
        response.setFat(0.4);
        response.setFiber(2.6);
        response.setSugar(1.5);
        response.setSodium(33.0);
        response.setWater(89.0);
        
        // Vitamins
        response.setVitaminA(31.0);
        response.setVitaminC(89.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.8);
        response.setVitaminK(102.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(0.6);
        response.setVitaminB6(0.2);
        response.setFolate(63.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.6);
        response.setCholine(18.7);
        
        // Minerals
        response.setCalcium(47.0);
        response.setIron(0.7);
        response.setMagnesium(21.0);
        response.setPhosphorus(66.0);
        response.setPotassium(316.0);
        response.setZinc(0.4);
        response.setCopper(0.0);
        response.setManganese(0.2);
        response.setSelenium(2.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCarrotNutrition(NutritionResponse response) {
        response.setFoodName("Carrot");
        response.setCalories(41.0);
        response.setProtein(0.9);
        response.setCarbohydrates(9.6);
        response.setFat(0.2);
        response.setFiber(2.8);
        response.setSugar(4.7);
        response.setSodium(69.0);
        response.setWater(88.0);
        
        // Vitamins
        response.setVitaminA(835.0);
        response.setVitaminC(5.9);
        response.setVitaminD(0.0);
        response.setVitaminE(0.7);
        response.setVitaminK(13.2);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(1.0);
        response.setVitaminB6(0.1);
        response.setFolate(19.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(8.8);
        
        // Minerals
        response.setCalcium(33.0);
        response.setIron(0.3);
        response.setMagnesium(12.0);
        response.setPhosphorus(35.0);
        response.setPotassium(320.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setTomatoNutrition(NutritionResponse response) {
        response.setFoodName("Tomato");
        response.setCalories(18.0);
        response.setProtein(0.9);
        response.setCarbohydrates(3.9);
        response.setFat(0.2);
        response.setFiber(1.2);
        response.setSugar(2.6);
        response.setSodium(5.0);
        response.setWater(94.5);
        
        // Vitamins
        response.setVitaminA(42.0);
        response.setVitaminC(14.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.5);
        response.setVitaminK(7.9);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.6);
        response.setVitaminB6(0.1);
        response.setFolate(15.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(6.7);
        
        // Minerals
        response.setCalcium(10.0);
        response.setIron(0.3);
        response.setMagnesium(11.0);
        response.setPhosphorus(24.0);
        response.setPotassium(237.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setOnionNutrition(NutritionResponse response) {
        response.setFoodName("Onion");
        response.setCalories(40.0);
        response.setProtein(1.1);
        response.setCarbohydrates(9.3);
        response.setFat(0.1);
        response.setFiber(1.7);
        response.setSugar(4.2);
        response.setSodium(4.0);
        response.setWater(89.1);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(7.4);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.4);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(19.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(6.1);
        
        // Minerals
        response.setCalcium(23.0);
        response.setIron(0.2);
        response.setMagnesium(10.0);
        response.setPhosphorus(29.0);
        response.setPotassium(146.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPotatoNutrition(NutritionResponse response) {
        response.setFoodName("Potato");
        response.setCalories(77.0);
        response.setProtein(2.0);
        response.setCarbohydrates(17.5);
        response.setFat(0.1);
        response.setFiber(2.2);
        response.setSugar(0.8);
        response.setSodium(6.0);
        response.setWater(79.3);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(19.7);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(2.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(1.1);
        response.setVitaminB6(0.3);
        response.setFolate(15.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(12.1);
        
        // Minerals
        response.setCalcium(12.0);
        response.setIron(0.8);
        response.setMagnesium(23.0);
        response.setPhosphorus(57.0);
        response.setPotassium(425.0);
        response.setZinc(0.3);
        response.setCopper(0.1);
        response.setManganese(0.2);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setFishNutrition(NutritionResponse response) {
        response.setFoodName("Fish");
        response.setCalories(206.0);
        response.setProtein(22.0);
        response.setCarbohydrates(0.0);
        response.setFat(12.0);
        response.setFiber(0.0);
        response.setSugar(0.0);
        response.setSodium(59.0);
        response.setWater(65.0);
        
        // Vitamins
        response.setVitaminA(12.0);
        response.setVitaminC(0.0);
        response.setVitaminD(4.0);
        response.setVitaminE(0.4);
        response.setVitaminK(0.1);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(2.9);
        response.setVitaminB6(0.3);
        response.setFolate(4.0);
        response.setVitaminB12(2.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(65.0);
        
        // Minerals
        response.setCalcium(12.0);
        response.setIron(0.8);
        response.setMagnesium(29.0);
        response.setPhosphorus(200.0);
        response.setPotassium(318.0);
        response.setZinc(0.4);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(36.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBeefNutrition(NutritionResponse response) {
        response.setFoodName("Beef");
        response.setCalories(250.0);
        response.setProtein(26.0);
        response.setCarbohydrates(0.0);
        response.setFat(15.0);
        response.setFiber(0.0);
        response.setSugar(0.0);
        response.setSodium(72.0);
        response.setWater(58.0);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.1);
        response.setVitaminE(0.3);
        response.setVitaminK(1.6);
        response.setThiamin(0.1);
        response.setRiboflavin(0.2);
        response.setNiacin(4.8);
        response.setVitaminB6(0.4);
        response.setFolate(6.0);
        response.setVitaminB12(2.6);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.5);
        response.setCholine(82.0);
        
        // Minerals
        response.setCalcium(18.0);
        response.setIron(2.6);
        response.setMagnesium(21.0);
        response.setPhosphorus(198.0);
        response.setPotassium(318.0);
        response.setZinc(4.8);
        response.setCopper(0.1);
        response.setManganese(0.0);
        response.setSelenium(21.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPorkNutrition(NutritionResponse response) {
        response.setFoodName("Pork");
        response.setCalories(242.0);
        response.setProtein(27.0);
        response.setCarbohydrates(0.0);
        response.setFat(14.0);
        response.setFiber(0.0);
        response.setSugar(0.0);
        response.setSodium(62.0);
        response.setWater(58.0);
        
        // Vitamins
        response.setVitaminA(2.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.1);
        response.setVitaminE(0.2);
        response.setVitaminK(0.0);
        response.setThiamin(0.7);
        response.setRiboflavin(0.2);
        response.setNiacin(4.2);
        response.setVitaminB6(0.4);
        response.setFolate(5.0);
        response.setVitaminB12(0.7);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.7);
        response.setCholine(75.0);
        
        // Minerals
        response.setCalcium(19.0);
        response.setIron(1.0);
        response.setMagnesium(20.0);
        response.setPhosphorus(200.0);
        response.setPotassium(318.0);
        response.setZinc(2.4);
        response.setCopper(0.1);
        response.setManganese(0.0);
        response.setSelenium(31.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setEggNutrition(NutritionResponse response) {
        response.setFoodName("Egg");
        response.setCalories(155.0);
        response.setProtein(13.0);
        response.setCarbohydrates(1.1);
        response.setFat(11.0);
        response.setFiber(0.0);
        response.setSugar(1.1);
        response.setSodium(142.0);
        response.setWater(75.0);
        
        // Vitamins
        response.setVitaminA(160.0);
        response.setVitaminC(0.0);
        response.setVitaminD(2.0);
        response.setVitaminE(1.0);
        response.setVitaminK(0.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.5);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(44.0);
        response.setVitaminB12(1.1);
        response.setBiotin(0.0);
        response.setPantothenicAcid(1.5);
        response.setCholine(294.0);
        
        // Minerals
        response.setCalcium(56.0);
        response.setIron(1.8);
        response.setMagnesium(12.0);
        response.setPhosphorus(198.0);
        response.setPotassium(138.0);
        response.setZinc(1.3);
        response.setCopper(0.1);
        response.setManganese(0.0);
        response.setSelenium(30.7);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCheeseNutrition(NutritionResponse response) {
        response.setFoodName("Cheese");
        response.setCalories(113.0);
        response.setProtein(25.0);
        response.setCarbohydrates(1.0);
        response.setFat(7.0);
        response.setFiber(0.0);
        response.setSugar(1.0);
        response.setSodium(621.0);
        response.setWater(37.0);
        
        // Vitamins
        response.setVitaminA(174.0);
        response.setVitaminC(0.0);
        response.setVitaminD(0.2);
        response.setVitaminE(0.3);
        response.setVitaminK(2.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.4);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(13.0);
        response.setVitaminB12(1.1);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(15.4);
        
        // Minerals
        response.setCalcium(710.0);
        response.setIron(0.1);
        response.setMagnesium(27.0);
        response.setPhosphorus(455.0);
        response.setPotassium(76.0);
        response.setZinc(2.8);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(14.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setYogurtNutrition(NutritionResponse response) {
        response.setFoodName("Yogurt");
        response.setCalories(59.0);
        response.setProtein(10.0);
        response.setCarbohydrates(3.6);
        response.setFat(0.4);
        response.setFiber(0.0);
        response.setSugar(3.2);
        response.setSodium(36.0);
        response.setWater(85.0);
        
        // Vitamins
        response.setVitaminA(27.0);
        response.setVitaminC(0.8);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.2);
        response.setThiamin(0.0);
        response.setRiboflavin(0.3);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(7.0);
        response.setVitaminB12(0.4);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.4);
        response.setCholine(15.2);
        
        // Minerals
        response.setCalcium(110.0);
        response.setIron(0.0);
        response.setMagnesium(11.0);
        response.setPhosphorus(135.0);
        response.setPotassium(141.0);
        response.setZinc(0.5);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(9.7);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBananaNutrition(NutritionResponse response) {
        response.setFoodName("Banana");
        response.setCalories(89.0);
        response.setProtein(1.1);
        response.setCarbohydrates(22.8);
        response.setFat(0.3);
        response.setFiber(2.6);
        response.setSugar(12.2);
        response.setSodium(1.0);
        response.setWater(74.9);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(8.7);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.5);
        response.setThiamin(0.0);
        response.setRiboflavin(0.1);
        response.setNiacin(0.7);
        response.setVitaminB6(0.4);
        response.setFolate(20.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(9.8);
        
        // Minerals
        response.setCalcium(5.0);
        response.setIron(0.3);
        response.setMagnesium(27.0);
        response.setPhosphorus(22.0);
        response.setPotassium(358.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.3);
        response.setSelenium(1.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setOrangeNutrition(NutritionResponse response) {
        response.setFoodName("Orange");
        response.setCalories(47.0);
        response.setProtein(0.9);
        response.setCarbohydrates(11.8);
        response.setFat(0.1);
        response.setFiber(2.4);
        response.setSugar(9.4);
        response.setSodium(0.0);
        response.setWater(86.8);
        
        // Vitamins
        response.setVitaminA(11.0);
        response.setVitaminC(53.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(0.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(0.3);
        response.setVitaminB6(0.1);
        response.setFolate(30.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(8.4);
        
        // Minerals
        response.setCalcium(40.0);
        response.setIron(0.1);
        response.setMagnesium(10.0);
        response.setPhosphorus(14.0);
        response.setPotassium(181.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setStrawberryNutrition(NutritionResponse response) {
        response.setFoodName("Strawberry");
        response.setCalories(32.0);
        response.setProtein(0.7);
        response.setCarbohydrates(7.7);
        response.setFat(0.3);
        response.setFiber(2.0);
        response.setSugar(4.9);
        response.setSodium(1.0);
        response.setWater(91.0);
        
        // Vitamins
        response.setVitaminA(1.0);
        response.setVitaminC(58.8);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(2.2);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.4);
        response.setVitaminB6(0.0);
        response.setFolate(24.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(5.7);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.4);
        response.setMagnesium(13.0);
        response.setPhosphorus(24.0);
        response.setPotassium(153.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.4);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGrapeNutrition(NutritionResponse response) {
        response.setFoodName("Grape");
        response.setCalories(62.0);
        response.setProtein(0.6);
        response.setCarbohydrates(16.0);
        response.setFat(0.2);
        response.setFiber(0.9);
        response.setSugar(16.0);
        response.setSodium(2.0);
        response.setWater(81.0);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(4.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(14.6);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.1);
        response.setFolate(2.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(5.6);
        
        // Minerals
        response.setCalcium(10.0);
        response.setIron(0.4);
        response.setMagnesium(7.0);
        response.setPhosphorus(20.0);
        response.setPotassium(191.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPineappleNutrition(NutritionResponse response) {
        response.setFoodName("Pineapple");
        response.setCalories(50.0);
        response.setProtein(0.5);
        response.setCarbohydrates(13.1);
        response.setFat(0.1);
        response.setFiber(1.4);
        response.setSugar(9.9);
        response.setSodium(1.0);
        response.setWater(86.0);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(47.8);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.7);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(0.5);
        response.setVitaminB6(0.1);
        response.setFolate(18.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(5.5);
        
        // Minerals
        response.setCalcium(13.0);
        response.setIron(0.3);
        response.setMagnesium(12.0);
        response.setPhosphorus(8.0);
        response.setPotassium(109.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.9);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setMangoNutrition(NutritionResponse response) {
        response.setFoodName("Mango");
        response.setCalories(60.0);
        response.setProtein(0.8);
        response.setCarbohydrates(15.0);
        response.setFat(0.4);
        response.setFiber(1.6);
        response.setSugar(13.7);
        response.setSodium(1.0);
        response.setWater(83.5);
        
        // Vitamins
        response.setVitaminA(54.0);
        response.setVitaminC(36.4);
        response.setVitaminD(0.0);
        response.setVitaminE(0.9);
        response.setVitaminK(4.2);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.7);
        response.setVitaminB6(0.1);
        response.setFolate(43.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(7.6);
        
        // Minerals
        response.setCalcium(11.0);
        response.setIron(0.2);
        response.setMagnesium(10.0);
        response.setPhosphorus(14.0);
        response.setPotassium(168.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPapayaNutrition(NutritionResponse response) {
        response.setFoodName("Papaya");
        response.setCalories(43.0);
        response.setProtein(0.5);
        response.setCarbohydrates(11.0);
        response.setFat(0.3);
        response.setFiber(1.7);
        response.setSugar(7.8);
        response.setSodium(8.0);
        response.setWater(88.0);
        
        // Vitamins
        response.setVitaminA(47.0);
        response.setVitaminC(60.9);
        response.setVitaminD(0.0);
        response.setVitaminE(0.7);
        response.setVitaminK(2.6);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.4);
        response.setVitaminB6(0.0);
        response.setFolate(37.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(6.1);
        
        // Minerals
        response.setCalcium(20.0);
        response.setIron(0.3);
        response.setMagnesium(21.0);
        response.setPhosphorus(10.0);
        response.setPotassium(182.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setWatermelonNutrition(NutritionResponse response) {
        response.setFoodName("Watermelon");
        response.setCalories(30.0);
        response.setProtein(0.6);
        response.setCarbohydrates(7.6);
        response.setFat(0.2);
        response.setFiber(0.4);
        response.setSugar(6.2);
        response.setSodium(1.0);
        response.setWater(91.5);
        
        // Vitamins
        response.setVitaminA(28.0);
        response.setVitaminC(8.1);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.1);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.0);
        response.setFolate(3.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(4.1);
        
        // Minerals
        response.setCalcium(7.0);
        response.setIron(0.2);
        response.setMagnesium(10.0);
        response.setPhosphorus(11.0);
        response.setPotassium(112.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCucumberNutrition(NutritionResponse response) {
        response.setFoodName("Cucumber");
        response.setCalories(16.0);
        response.setProtein(0.7);
        response.setCarbohydrates(4.0);
        response.setFat(0.1);
        response.setFiber(0.5);
        response.setSugar(1.7);
        response.setSodium(2.0);
        response.setWater(95.0);
        
        // Vitamins
        response.setVitaminA(5.0);
        response.setVitaminC(2.8);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(16.4);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.1);
        response.setVitaminB6(0.0);
        response.setFolate(7.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(6.0);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.3);
        response.setMagnesium(13.0);
        response.setPhosphorus(24.0);
        response.setPotassium(147.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPepperNutrition(NutritionResponse response) {
        response.setFoodName("Pepper");
        response.setCalories(20.0);
        response.setProtein(0.9);
        response.setCarbohydrates(4.6);
        response.setFat(0.2);
        response.setFiber(1.5);
        response.setSugar(2.4);
        response.setSodium(3.0);
        response.setWater(92.0);
        
        // Vitamins
        response.setVitaminA(18.0);
        response.setVitaminC(80.4);
        response.setVitaminD(0.0);
        response.setVitaminE(0.4);
        response.setVitaminK(7.4);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.5);
        response.setVitaminB6(0.2);
        response.setFolate(10.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(5.5);
        
        // Minerals
        response.setCalcium(10.0);
        response.setIron(0.3);
        response.setMagnesium(10.0);
        response.setPhosphorus(20.0);
        response.setPotassium(175.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCabbageNutrition(NutritionResponse response) {
        response.setFoodName("Cabbage");
        response.setCalories(25.0);
        response.setProtein(1.3);
        response.setCarbohydrates(5.8);
        response.setFat(0.1);
        response.setFiber(2.5);
        response.setSugar(3.2);
        response.setSodium(18.0);
        response.setWater(92.0);
        
        // Vitamins
        response.setVitaminA(5.0);
        response.setVitaminC(36.6);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(76.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.1);
        response.setFolate(43.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(10.7);
        
        // Minerals
        response.setCalcium(40.0);
        response.setIron(0.5);
        response.setMagnesium(12.0);
        response.setPhosphorus(26.0);
        response.setPotassium(170.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.2);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCauliflowerNutrition(NutritionResponse response) {
        response.setFoodName("Cauliflower");
        response.setCalories(25.0);
        response.setProtein(1.9);
        response.setCarbohydrates(5.0);
        response.setFat(0.3);
        response.setFiber(2.0);
        response.setSugar(1.9);
        response.setSodium(30.0);
        response.setWater(92.0);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(48.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(15.5);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(0.5);
        response.setVitaminB6(0.2);
        response.setFolate(57.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.7);
        response.setCholine(44.3);
        
        // Minerals
        response.setCalcium(22.0);
        response.setIron(0.4);
        response.setMagnesium(15.0);
        response.setPhosphorus(44.0);
        response.setPotassium(299.0);
        response.setZinc(0.3);
        response.setCopper(0.0);
        response.setManganese(0.2);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setAsparagusNutrition(NutritionResponse response) {
        response.setFoodName("Asparagus");
        response.setCalories(20.0);
        response.setProtein(2.2);
        response.setCarbohydrates(3.9);
        response.setFat(0.1);
        response.setFiber(2.1);
        response.setSugar(1.9);
        response.setSodium(2.0);
        response.setWater(93.0);
        
        // Vitamins
        response.setVitaminA(38.0);
        response.setVitaminC(5.6);
        response.setVitaminD(0.0);
        response.setVitaminE(1.1);
        response.setVitaminK(41.6);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(1.0);
        response.setVitaminB6(0.1);
        response.setFolate(52.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(16.0);
        
        // Minerals
        response.setCalcium(24.0);
        response.setIron(2.1);
        response.setMagnesium(14.0);
        response.setPhosphorus(52.0);
        response.setPotassium(202.0);
        response.setZinc(0.5);
        response.setCopper(0.2);
        response.setManganese(0.2);
        response.setSelenium(2.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCeleryNutrition(NutritionResponse response) {
        response.setFoodName("Celery");
        response.setCalories(16.0);
        response.setProtein(0.7);
        response.setCarbohydrates(3.0);
        response.setFat(0.2);
        response.setFiber(1.6);
        response.setSugar(1.4);
        response.setSodium(80.0);
        response.setWater(95.0);
        
        // Vitamins
        response.setVitaminA(22.0);
        response.setVitaminC(3.1);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(29.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.3);
        response.setVitaminB6(0.1);
        response.setFolate(36.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(6.1);
        
        // Minerals
        response.setCalcium(40.0);
        response.setIron(0.2);
        response.setMagnesium(11.0);
        response.setPhosphorus(24.0);
        response.setPotassium(260.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.1);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBeetrootNutrition(NutritionResponse response) {
        response.setFoodName("Beetroot");
        response.setCalories(43.0);
        response.setProtein(1.6);
        response.setCarbohydrates(9.6);
        response.setFat(0.2);
        response.setFiber(2.8);
        response.setSugar(6.8);
        response.setSodium(78.0);
        response.setWater(87.6);
        
        // Vitamins
        response.setVitaminA(2.0);
        response.setVitaminC(4.9);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.2);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.3);
        response.setVitaminB6(0.1);
        response.setFolate(109.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(6.0);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.8);
        response.setMagnesium(23.0);
        response.setPhosphorus(40.0);
        response.setPotassium(325.0);
        response.setZinc(0.4);
        response.setCopper(0.1);
        response.setManganese(0.3);
        response.setSelenium(0.7);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setSweetPotatoNutrition(NutritionResponse response) {
        response.setFoodName("Sweet Potato");
        response.setCalories(86.0);
        response.setProtein(1.6);
        response.setCarbohydrates(20.1);
        response.setFat(0.1);
        response.setFiber(3.0);
        response.setSugar(4.2);
        response.setSodium(54.0);
        response.setWater(77.3);
        
        // Vitamins
        response.setVitaminA(709.0);
        response.setVitaminC(2.4);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(1.8);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(0.6);
        response.setVitaminB6(0.2);
        response.setFolate(11.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.8);
        response.setCholine(12.3);
        
        // Minerals
        response.setCalcium(30.0);
        response.setIron(0.6);
        response.setMagnesium(25.0);
        response.setPhosphorus(47.0);
        response.setPotassium(337.0);
        response.setZinc(0.3);
        response.setCopper(0.2);
        response.setManganese(0.3);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCornNutrition(NutritionResponse response) {
        response.setFoodName("Corn");
        response.setCalories(86.0);
        response.setProtein(3.3);
        response.setCarbohydrates(19.0);
        response.setFat(1.2);
        response.setFiber(2.7);
        response.setSugar(3.2);
        response.setSodium(15.0);
        response.setWater(76.0);
        
        // Vitamins
        response.setVitaminA(9.0);
        response.setVitaminC(6.8);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.3);
        response.setThiamin(0.2);
        response.setRiboflavin(0.1);
        response.setNiacin(1.8);
        response.setVitaminB6(0.1);
        response.setFolate(42.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.8);
        response.setCholine(23.0);
        
        // Minerals
        response.setCalcium(2.0);
        response.setIron(0.5);
        response.setMagnesium(37.0);
        response.setPhosphorus(89.0);
        response.setPotassium(270.0);
        response.setZinc(0.5);
        response.setCopper(0.1);
        response.setManganese(0.2);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPeasNutrition(NutritionResponse response) {
        response.setFoodName("Peas");
        response.setCalories(81.0);
        response.setProtein(5.4);
        response.setCarbohydrates(14.5);
        response.setFat(0.4);
        response.setFiber(5.7);
        response.setSugar(5.7);
        response.setSodium(5.0);
        response.setWater(78.9);
        
        // Vitamins
        response.setVitaminA(38.0);
        response.setVitaminC(40.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(24.8);
        response.setThiamin(0.3);
        response.setRiboflavin(0.1);
        response.setNiacin(2.1);
        response.setVitaminB6(0.2);
        response.setFolate(65.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(28.4);
        
        // Minerals
        response.setCalcium(25.0);
        response.setIron(1.5);
        response.setMagnesium(33.0);
        response.setPhosphorus(108.0);
        response.setPotassium(244.0);
        response.setZinc(1.2);
        response.setCopper(0.2);
        response.setManganese(0.4);
        response.setSelenium(1.8);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBeansNutrition(NutritionResponse response) {
        response.setFoodName("Beans");
        response.setCalories(127.0);
        response.setProtein(8.7);
        response.setCarbohydrates(22.8);
        response.setFat(0.5);
        response.setFiber(6.4);
        response.setSugar(0.3);
        response.setSodium(2.0);
        response.setWater(60.3);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(1.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(1.5);
        response.setThiamin(0.2);
        response.setRiboflavin(0.1);
        response.setNiacin(0.5);
        response.setVitaminB6(0.1);
        response.setFolate(33.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(30.5);
        
        // Minerals
        response.setCalcium(28.0);
        response.setIron(2.1);
        response.setMagnesium(70.0);
        response.setPhosphorus(140.0);
        response.setPotassium(179.0);
        response.setZinc(1.0);
        response.setCopper(0.2);
        response.setManganese(0.4);
        response.setSelenium(1.2);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setMushroomNutrition(NutritionResponse response) {
        response.setFoodName("Mushroom");
        response.setCalories(22.0);
        response.setProtein(3.1);
        response.setCarbohydrates(3.3);
        response.setFat(0.3);
        response.setFiber(1.0);
        response.setSugar(2.0);
        response.setSodium(5.0);
        response.setWater(92.5);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(2.1);
        response.setVitaminD(0.0);
        response.setVitaminE(0.0);
        response.setVitaminK(0.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.4);
        response.setNiacin(3.6);
        response.setVitaminB6(0.1);
        response.setFolate(17.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(1.5);
        response.setCholine(17.3);
        
        // Minerals
        response.setCalcium(3.0);
        response.setIron(0.5);
        response.setMagnesium(9.0);
        response.setPhosphorus(86.0);
        response.setPotassium(318.0);
        response.setZinc(0.5);
        response.setCopper(0.3);
        response.setManganese(0.0);
        response.setSelenium(9.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setAvocadoNutrition(NutritionResponse response) {
        response.setFoodName("Avocado");
        response.setCalories(160.0);
        response.setProtein(2.0);
        response.setCarbohydrates(9.0);
        response.setFat(15.0);
        response.setFiber(7.0);
        response.setSugar(0.7);
        response.setSodium(7.0);
        response.setWater(73.0);
        
        // Vitamins
        response.setVitaminA(7.0);
        response.setVitaminC(10.0);
        response.setVitaminD(0.0);
        response.setVitaminE(2.1);
        response.setVitaminK(21.0);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(1.7);
        response.setVitaminB6(0.3);
        response.setFolate(81.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(1.4);
        response.setCholine(14.2);
        
        // Minerals
        response.setCalcium(12.0);
        response.setIron(0.6);
        response.setMagnesium(29.0);
        response.setPhosphorus(52.0);
        response.setPotassium(485.0);
        response.setZinc(0.6);
        response.setCopper(0.2);
        response.setManganese(0.1);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setLemonNutrition(NutritionResponse response) {
        response.setFoodName("Lemon");
        response.setCalories(29.0);
        response.setProtein(1.1);
        response.setCarbohydrates(9.3);
        response.setFat(0.3);
        response.setFiber(2.8);
        response.setSugar(2.5);
        response.setSodium(2.0);
        response.setWater(88.9);
        
        // Vitamins
        response.setVitaminA(1.0);
        response.setVitaminC(53.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(0.0);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(11.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(5.1);
        
        // Minerals
        response.setCalcium(26.0);
        response.setIron(0.6);
        response.setMagnesium(8.0);
        response.setPhosphorus(16.0);
        response.setPotassium(138.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setLimeNutrition(NutritionResponse response) {
        response.setFoodName("Lime");
        response.setCalories(30.0);
        response.setProtein(0.7);
        response.setCarbohydrates(10.5);
        response.setFat(0.2);
        response.setFiber(2.8);
        response.setSugar(1.7);
        response.setSodium(2.0);
        response.setWater(88.3);
        
        // Vitamins
        response.setVitaminA(2.0);
        response.setVitaminC(29.1);
        response.setVitaminD(0.0);
        response.setVitaminE(0.2);
        response.setVitaminK(0.0);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.0);
        response.setFolate(8.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(5.1);
        
        // Minerals
        response.setCalcium(33.0);
        response.setIron(0.6);
        response.setMagnesium(6.0);
        response.setPhosphorus(18.0);
        response.setPotassium(102.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.0);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGrapefruitNutrition(NutritionResponse response) {
        response.setFoodName("Grapefruit");
        response.setCalories(42.0);
        response.setProtein(0.8);
        response.setCarbohydrates(10.7);
        response.setFat(0.1);
        response.setFiber(1.6);
        response.setSugar(6.9);
        response.setSodium(0.0);
        response.setWater(88.1);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(31.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(0.0);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.0);
        response.setFolate(13.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(7.7);
        
        // Minerals
        response.setCalcium(22.0);
        response.setIron(0.1);
        response.setMagnesium(9.0);
        response.setPhosphorus(18.0);
        response.setPotassium(135.0);
        response.setZinc(0.1);
        response.setCopper(0.0);
        response.setManganese(0.0);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPeachNutrition(NutritionResponse response) {
        response.setFoodName("Peach");
        response.setCalories(39.0);
        response.setProtein(0.9);
        response.setCarbohydrates(9.5);
        response.setFat(0.3);
        response.setFiber(1.5);
        response.setSugar(8.4);
        response.setSodium(0.0);
        response.setWater(88.9);
        
        // Vitamins
        response.setVitaminA(16.0);
        response.setVitaminC(6.6);
        response.setVitaminD(0.0);
        response.setVitaminE(0.7);
        response.setVitaminK(2.6);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.8);
        response.setVitaminB6(0.0);
        response.setFolate(4.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(6.1);
        
        // Minerals
        response.setCalcium(6.0);
        response.setIron(0.3);
        response.setMagnesium(9.0);
        response.setPhosphorus(20.0);
        response.setPotassium(190.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPearNutrition(NutritionResponse response) {
        response.setFoodName("Pear");
        response.setCalories(57.0);
        response.setProtein(0.4);
        response.setCarbohydrates(15.2);
        response.setFat(0.1);
        response.setFiber(3.1);
        response.setSugar(9.8);
        response.setSodium(1.0);
        response.setWater(84.0);
        
        // Vitamins
        response.setVitaminA(1.0);
        response.setVitaminC(4.3);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(4.4);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.0);
        response.setFolate(7.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(5.1);
        
        // Minerals
        response.setCalcium(9.0);
        response.setIron(0.2);
        response.setMagnesium(7.0);
        response.setPhosphorus(12.0);
        response.setPotassium(116.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.0);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCherryNutrition(NutritionResponse response) {
        response.setFoodName("Cherry");
        response.setCalories(63.0);
        response.setProtein(1.0);
        response.setCarbohydrates(16.0);
        response.setFat(0.2);
        response.setFiber(2.1);
        response.setSugar(12.8);
        response.setSodium(0.0);
        response.setWater(82.2);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(7.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(2.1);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.2);
        response.setVitaminB6(0.0);
        response.setFolate(4.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(6.1);
        
        // Minerals
        response.setCalcium(13.0);
        response.setIron(0.4);
        response.setMagnesium(11.0);
        response.setPhosphorus(21.0);
        response.setPotassium(222.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.0);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setKiwiNutrition(NutritionResponse response) {
        response.setFoodName("Kiwi");
        response.setCalories(61.0);
        response.setProtein(1.1);
        response.setCarbohydrates(14.7);
        response.setFat(0.5);
        response.setFiber(3.0);
        response.setSugar(9.0);
        response.setSodium(3.0);
        response.setWater(83.0);
        
        // Vitamins
        response.setVitaminA(4.0);
        response.setVitaminC(92.7);
        response.setVitaminD(0.0);
        response.setVitaminE(1.5);
        response.setVitaminK(40.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.3);
        response.setVitaminB6(0.1);
        response.setFolate(25.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(7.8);
        
        // Minerals
        response.setCalcium(34.0);
        response.setIron(0.3);
        response.setMagnesium(17.0);
        response.setPhosphorus(34.0);
        response.setPotassium(312.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.2);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBlueberryNutrition(NutritionResponse response) {
        response.setFoodName("Blueberry");
        response.setCalories(57.0);
        response.setProtein(0.7);
        response.setCarbohydrates(14.5);
        response.setFat(0.3);
        response.setFiber(2.4);
        response.setSugar(10.0);
        response.setSodium(1.0);
        response.setWater(84.2);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(9.7);
        response.setVitaminD(0.0);
        response.setVitaminE(0.6);
        response.setVitaminK(19.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.4);
        response.setVitaminB6(0.1);
        response.setFolate(6.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(6.0);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.3);
        response.setMagnesium(6.0);
        response.setPhosphorus(12.0);
        response.setPotassium(77.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.3);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setRaspberryNutrition(NutritionResponse response) {
        response.setFoodName("Raspberry");
        response.setCalories(52.0);
        response.setProtein(1.2);
        response.setCarbohydrates(11.9);
        response.setFat(0.7);
        response.setFiber(6.5);
        response.setSugar(4.4);
        response.setSodium(1.0);
        response.setWater(85.8);
        
        // Vitamins
        response.setVitaminA(2.0);
        response.setVitaminC(26.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.9);
        response.setVitaminK(7.8);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.6);
        response.setVitaminB6(0.1);
        response.setFolate(21.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(12.3);
        
        // Minerals
        response.setCalcium(25.0);
        response.setIron(0.7);
        response.setMagnesium(22.0);
        response.setPhosphorus(29.0);
        response.setPotassium(151.0);
        response.setZinc(0.4);
        response.setCopper(0.1);
        response.setManganese(0.7);
        response.setSelenium(0.2);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setCranberryNutrition(NutritionResponse response) {
        response.setFoodName("Cranberry");
        response.setCalories(46.0);
        response.setProtein(0.4);
        response.setCarbohydrates(12.2);
        response.setFat(0.1);
        response.setFiber(4.6);
        response.setSugar(4.0);
        response.setSodium(2.0);
        response.setWater(87.1);
        
        // Vitamins
        response.setVitaminA(3.0);
        response.setVitaminC(13.3);
        response.setVitaminD(0.0);
        response.setVitaminE(1.2);
        response.setVitaminK(5.1);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.1);
        response.setVitaminB6(0.1);
        response.setFolate(1.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(5.5);
        
        // Minerals
        response.setCalcium(8.0);
        response.setIron(0.3);
        response.setMagnesium(6.0);
        response.setPhosphorus(13.0);
        response.setPotassium(85.0);
        response.setZinc(0.1);
        response.setCopper(0.1);
        response.setManganese(0.4);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setApricotNutrition(NutritionResponse response) {
        response.setFoodName("Apricot");
        response.setCalories(48.0);
        response.setProtein(1.4);
        response.setCarbohydrates(11.1);
        response.setFat(0.4);
        response.setFiber(2.0);
        response.setSugar(9.2);
        response.setSodium(1.0);
        response.setWater(86.4);
        
        // Vitamins
        response.setVitaminA(96.0);
        response.setVitaminC(10.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.9);
        response.setVitaminK(3.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.6);
        response.setVitaminB6(0.1);
        response.setFolate(9.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(2.8);
        
        // Minerals
        response.setCalcium(13.0);
        response.setIron(0.4);
        response.setMagnesium(10.0);
        response.setPhosphorus(23.0);
        response.setPotassium(259.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.1);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGuavaNutrition(NutritionResponse response) {
        response.setFoodName("Guava");
        response.setCalories(68.0);
        response.setProtein(2.6);
        response.setCarbohydrates(14.3);
        response.setFat(1.0);
        response.setFiber(5.4);
        response.setSugar(8.9);
        response.setSodium(1.0);
        response.setWater(80.8);
        
        // Vitamins
        response.setVitaminA(31.0);
        response.setVitaminC(228.3);
        response.setVitaminD(0.0);
        response.setVitaminE(0.7);
        response.setVitaminK(2.6);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(1.1);
        response.setVitaminB6(0.1);
        response.setFolate(49.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.5);
        response.setCholine(7.6);
        
        // Minerals
        response.setCalcium(18.0);
        response.setIron(0.3);
        response.setMagnesium(22.0);
        response.setPhosphorus(40.0);
        response.setPotassium(417.0);
        response.setZinc(0.2);
        response.setCopper(0.2);
        response.setManganese(0.2);
        response.setSelenium(0.6);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setOkraNutrition(NutritionResponse response) {
        response.setFoodName("Okra");
        response.setCalories(33.0);
        response.setProtein(1.9);
        response.setCarbohydrates(7.5);
        response.setFat(0.2);
        response.setFiber(3.2);
        response.setSugar(1.5);
        response.setSodium(7.0);
        response.setWater(89.6);
        
        // Vitamins
        response.setVitaminA(36.0);
        response.setVitaminC(23.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(31.3);
        response.setThiamin(0.2);
        response.setRiboflavin(0.1);
        response.setNiacin(1.0);
        response.setVitaminB6(0.2);
        response.setFolate(60.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(12.3);
        
        // Minerals
        response.setCalcium(82.0);
        response.setIron(0.6);
        response.setMagnesium(57.0);
        response.setPhosphorus(61.0);
        response.setPotassium(299.0);
        response.setZinc(0.6);
        response.setCopper(0.1);
        response.setManganese(0.8);
        response.setSelenium(0.7);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setEggplantNutrition(NutritionResponse response) {
        response.setFoodName("Eggplant");
        response.setCalories(25.0);
        response.setProtein(1.0);
        response.setCarbohydrates(5.9);
        response.setFat(0.2);
        response.setFiber(3.0);
        response.setSugar(3.5);
        response.setSodium(2.0);
        response.setWater(92.3);
        
        // Vitamins
        response.setVitaminA(1.0);
        response.setVitaminC(2.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(3.5);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.6);
        response.setVitaminB6(0.1);
        response.setFolate(22.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(6.9);
        
        // Minerals
        response.setCalcium(9.0);
        response.setIron(0.2);
        response.setMagnesium(14.0);
        response.setPhosphorus(24.0);
        response.setPotassium(229.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.2);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setZucchiniNutrition(NutritionResponse response) {
        response.setFoodName("Zucchini");
        response.setCalories(17.0);
        response.setProtein(1.2);
        response.setCarbohydrates(3.1);
        response.setFat(0.3);
        response.setFiber(1.0);
        response.setSugar(2.5);
        response.setSodium(8.0);
        response.setWater(94.8);
        
        // Vitamins
        response.setVitaminA(10.0);
        response.setVitaminC(17.9);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(4.3);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.5);
        response.setVitaminB6(0.2);
        response.setFolate(24.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(9.5);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.4);
        response.setMagnesium(18.0);
        response.setPhosphorus(38.0);
        response.setPotassium(261.0);
        response.setZinc(0.2);
        response.setCopper(0.1);
        response.setManganese(0.2);
        response.setSelenium(0.2);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setPumpkinNutrition(NutritionResponse response) {
        response.setFoodName("Pumpkin");
        response.setCalories(26.0);
        response.setProtein(1.0);
        response.setCarbohydrates(6.5);
        response.setFat(0.1);
        response.setFiber(0.5);
        response.setSugar(2.8);
        response.setSodium(1.0);
        response.setWater(91.6);
        
        // Vitamins
        response.setVitaminA(426.0);
        response.setVitaminC(9.0);
        response.setVitaminD(0.0);
        response.setVitaminE(1.1);
        response.setVitaminK(1.1);
        response.setThiamin(0.1);
        response.setRiboflavin(0.0);
        response.setNiacin(0.6);
        response.setVitaminB6(0.1);
        response.setFolate(16.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.3);
        response.setCholine(8.2);
        
        // Minerals
        response.setCalcium(21.0);
        response.setIron(0.8);
        response.setMagnesium(12.0);
        response.setPhosphorus(44.0);
        response.setPotassium(340.0);
        response.setZinc(0.3);
        response.setCopper(0.1);
        response.setManganese(0.1);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGarlicNutrition(NutritionResponse response) {
        response.setFoodName("Garlic");
        response.setCalories(149.0);
        response.setProtein(6.4);
        response.setCarbohydrates(33.1);
        response.setFat(0.5);
        response.setFiber(2.1);
        response.setSugar(1.0);
        response.setSodium(17.0);
        response.setWater(58.6);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(31.2);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(1.7);
        response.setThiamin(0.2);
        response.setRiboflavin(0.1);
        response.setNiacin(0.7);
        response.setVitaminB6(1.2);
        response.setFolate(3.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.6);
        response.setCholine(23.2);
        
        // Minerals
        response.setCalcium(181.0);
        response.setIron(1.7);
        response.setMagnesium(25.0);
        response.setPhosphorus(153.0);
        response.setPotassium(401.0);
        response.setZinc(1.2);
        response.setCopper(0.3);
        response.setManganese(1.7);
        response.setSelenium(14.2);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setGingerNutrition(NutritionResponse response) {
        response.setFoodName("Ginger");
        response.setCalories(80.0);
        response.setProtein(1.8);
        response.setCarbohydrates(17.8);
        response.setFat(0.8);
        response.setFiber(2.0);
        response.setSugar(1.7);
        response.setSodium(13.0);
        response.setWater(78.9);
        
        // Vitamins
        response.setVitaminA(0.0);
        response.setVitaminC(5.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.3);
        response.setVitaminK(0.1);
        response.setThiamin(0.0);
        response.setRiboflavin(0.0);
        response.setNiacin(0.8);
        response.setVitaminB6(0.2);
        response.setFolate(11.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.2);
        response.setCholine(28.8);
        
        // Minerals
        response.setCalcium(16.0);
        response.setIron(0.6);
        response.setMagnesium(43.0);
        response.setPhosphorus(34.0);
        response.setPotassium(415.0);
        response.setZinc(0.3);
        response.setCopper(0.2);
        response.setManganese(0.2);
        response.setSelenium(0.7);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setArugulaNutrition(NutritionResponse response) {
        response.setFoodName("Arugula");
        response.setCalories(25.0);
        response.setProtein(2.6);
        response.setCarbohydrates(3.7);
        response.setFat(0.7);
        response.setFiber(1.6);
        response.setSugar(2.1);
        response.setSodium(27.0);
        response.setWater(91.7);
        
        // Vitamins
        response.setVitaminA(119.0);
        response.setVitaminC(15.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.4);
        response.setVitaminK(108.6);
        response.setThiamin(0.0);
        response.setRiboflavin(0.1);
        response.setNiacin(0.3);
        response.setVitaminB6(0.1);
        response.setFolate(97.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.4);
        response.setCholine(15.3);
        
        // Minerals
        response.setCalcium(160.0);
        response.setIron(1.5);
        response.setMagnesium(47.0);
        response.setPhosphorus(52.0);
        response.setPotassium(369.0);
        response.setZinc(0.5);
        response.setCopper(0.1);
        response.setManganese(0.3);
        response.setSelenium(0.3);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setBokChoyNutrition(NutritionResponse response) {
        response.setFoodName("Bok Choy");
        response.setCalories(13.0);
        response.setProtein(1.5);
        response.setCarbohydrates(2.2);
        response.setFat(0.2);
        response.setFiber(1.0);
        response.setSugar(1.2);
        response.setSodium(65.0);
        response.setWater(95.3);
        
        // Vitamins
        response.setVitaminA(223.0);
        response.setVitaminC(45.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(45.5);
        response.setThiamin(0.0);
        response.setRiboflavin(0.1);
        response.setNiacin(0.5);
        response.setVitaminB6(0.2);
        response.setFolate(66.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(6.4);
        
        // Minerals
        response.setCalcium(105.0);
        response.setIron(0.8);
        response.setMagnesium(19.0);
        response.setPhosphorus(37.0);
        response.setPotassium(252.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.2);
        response.setSelenium(0.5);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
    
    private void setRomaineLettuceNutrition(NutritionResponse response) {
        response.setFoodName("Romaine Lettuce");
        response.setCalories(17.0);
        response.setProtein(1.2);
        response.setCarbohydrates(3.3);
        response.setFat(0.3);
        response.setFiber(2.1);
        response.setSugar(1.2);
        response.setSodium(8.0);
        response.setWater(94.6);
        
        // Vitamins
        response.setVitaminA(436.0);
        response.setVitaminC(4.0);
        response.setVitaminD(0.0);
        response.setVitaminE(0.1);
        response.setVitaminK(102.5);
        response.setThiamin(0.1);
        response.setRiboflavin(0.1);
        response.setNiacin(0.4);
        response.setVitaminB6(0.1);
        response.setFolate(136.0);
        response.setVitaminB12(0.0);
        response.setBiotin(0.0);
        response.setPantothenicAcid(0.1);
        response.setCholine(9.9);
        
        // Minerals
        response.setCalcium(33.0);
        response.setIron(0.9);
        response.setMagnesium(14.0);
        response.setPhosphorus(30.0);
        response.setPotassium(247.0);
        response.setZinc(0.2);
        response.setCopper(0.0);
        response.setManganese(0.2);
        response.setSelenium(0.4);
        response.setChromium(0.0);
        response.setMolybdenum(0.0);
        response.setIodine(0.0);
        response.setFluoride(0.0);
    }
}
