package com.iam.service;

import com.iam.dto.DiaryAnalysisResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIDiaryAnalysisService {
    
    @Value("${ai.api.provider:huggingface}")
    private String aiProvider;
    
    @Value("${ai.api.key:}")
    private String apiKey;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public DiaryAnalysisResponse analyzeDiaryEntry(String content) {
        System.out.println("🤖 AI Diary Analysis Request: " + content.substring(0, Math.min(100, content.length())) + "...");
        System.out.println("🔧 Using AI Provider: " + aiProvider);
        
        try {
            switch (aiProvider.toLowerCase()) {
                case "huggingface":
                    System.out.println("🚀 Calling Hugging Face AI for diary analysis...");
                    return analyzeWithHuggingFace(content);
                case "openai":
                    System.out.println("🚀 Calling OpenAI GPT-3.5 for diary analysis...");
                    return analyzeWithOpenAI(content);
                case "gemini":
                    System.out.println("🚀 Calling Google Gemini for diary analysis...");
                    return analyzeWithGemini(content);
                default:
                    System.out.println("⚠️ Unknown AI provider, using fallback");
                    return analyzeWithFallback(content);
            }
        } catch (Exception e) {
            System.out.println("❌ AI Error: " + e.getMessage());
            System.out.println("🛡️ Falling back to basic analysis...");
            return analyzeWithFallback(content);
        }
    }
    
    private DiaryAnalysisResponse analyzeWithGemini(String content) {
        String prompt = createDiaryAnalysisPrompt(content);
        System.out.println("📝 Gemini Diary Prompt: " + prompt.substring(0, Math.min(200, prompt.length())) + "...");
        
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
            System.out.println("🌐 Calling Gemini API for diary analysis...");
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            System.out.println("📊 Gemini Response Status: " + response.getStatusCode());
            
            if (response.getStatusCode() == HttpStatus.OK) {
                DiaryAnalysisResponse result = parseGeminiResponse(response.getBody());
                System.out.println("✅ Gemini Diary Analysis Complete");
                return result;
            } else {
                System.out.println("❌ Gemini API returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("❌ Gemini API error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("🛡️ Falling back to basic analysis for diary entry");
        return analyzeWithFallback(content);
    }
    
    private DiaryAnalysisResponse analyzeWithOpenAI(String content) {
        String prompt = createDiaryAnalysisPrompt(content);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-3.5-turbo");
        requestBody.put("messages", new Object[]{
            Map.of("role", "user", "content", prompt)
        });
        requestBody.put("max_tokens", 500);
        requestBody.put("temperature", 0.3);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                "https://api.openai.com/v1/chat/completions",
                request,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return parseOpenAIResponse(response.getBody());
            }
        } catch (Exception e) {
            System.err.println("OpenAI API error: " + e.getMessage());
        }
        
        return analyzeWithFallback(content);
    }
    
    private DiaryAnalysisResponse analyzeWithHuggingFace(String content) {
        // Hugging Face implementation would go here
        // For now, fallback to basic analysis
        return analyzeWithFallback(content);
    }
    
    private String createDiaryAnalysisPrompt(String content) {
        return "Analyze this diary entry and provide insights in JSON format:\n\n" +
               "Diary Entry: " + content + "\n\n" +
               "Please analyze and return a JSON response with the following structure:\n" +
               "{\n" +
               "  \"skillsDemonstrated\": [\"skill1\", \"skill2\", \"skill3\"],\n" +
               "  \"weaknessesIdentified\": [\"weakness1\", \"weakness2\"],\n" +
               "  \"moodAnalysis\": \"Brief mood assessment\",\n" +
               "  \"summary\": \"Brief summary of the day\",\n" +
               "  \"positivityScore\": 0.75,\n" +
               "  \"suggestedTags\": [\"tag1\", \"tag2\", \"tag3\"]\n" +
               "}\n\n" +
               "Guidelines:\n" +
               "- Skills: Identify positive behaviors, achievements, or strengths shown\n" +
               "- Weaknesses: Identify areas for improvement or challenges faced\n" +
               "- Mood: Assess overall emotional tone (positive, negative, neutral, mixed)\n" +
               "- Summary: 1-2 sentence summary of the main themes\n" +
               "- Positivity Score: 0.0 (very negative) to 1.0 (very positive)\n" +
               "- Tags: Relevant keywords that describe the entry\n" +
               "Return only the JSON response, no additional text.";
    }
    
    private DiaryAnalysisResponse parseGeminiResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode candidates = root.get("candidates");
            if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).get("content");
                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.isArray() && parts.size() > 0) {
                        String text = parts.get(0).get("text").asText();
                        return parseAnalysisText(text);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing Gemini response: " + e.getMessage());
        }
        return analyzeWithFallback("");
    }
    
    private DiaryAnalysisResponse parseOpenAIResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).get("message").get("content").asText();
                return parseAnalysisText(content);
            }
        } catch (Exception e) {
            System.err.println("Error parsing OpenAI response: " + e.getMessage());
        }
        return analyzeWithFallback("");
    }
    
    private DiaryAnalysisResponse parseAnalysisText(String text) {
        try {
            // Try to extract JSON from the response
            int jsonStart = text.indexOf("{");
            int jsonEnd = text.lastIndexOf("}") + 1;
            if (jsonStart != -1 && jsonEnd > jsonStart) {
                String jsonText = text.substring(jsonStart, jsonEnd);
                return objectMapper.readValue(jsonText, DiaryAnalysisResponse.class);
            }
        } catch (Exception e) {
            System.err.println("Error parsing analysis text: " + e.getMessage());
        }
        return analyzeWithFallback("");
    }
    
    private DiaryAnalysisResponse analyzeWithFallback(String content) {
        // Basic fallback analysis
        List<String> skills = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();
        List<String> tags = new ArrayList<>();
        
        String lowerContent = content.toLowerCase();
        
        // Basic keyword analysis
        if (lowerContent.contains("work") || lowerContent.contains("job") || lowerContent.contains("project")) {
            skills.add("Professional Development");
            tags.add("work");
        }
        if (lowerContent.contains("exercise") || lowerContent.contains("gym") || lowerContent.contains("workout")) {
            skills.add("Physical Fitness");
            tags.add("fitness");
        }
        if (lowerContent.contains("study") || lowerContent.contains("learn") || lowerContent.contains("read")) {
            skills.add("Learning");
            tags.add("education");
        }
        if (lowerContent.contains("friend") || lowerContent.contains("family") || lowerContent.contains("social")) {
            skills.add("Social Connection");
            tags.add("social");
        }
        
        // Basic mood analysis
        String moodAnalysis = "Neutral";
        double positivityScore = 0.5;
        
        if (lowerContent.contains("happy") || lowerContent.contains("great") || lowerContent.contains("awesome") || 
            lowerContent.contains("excited") || lowerContent.contains("amazing")) {
            moodAnalysis = "Positive";
            positivityScore = 0.8;
        } else if (lowerContent.contains("sad") || lowerContent.contains("bad") || lowerContent.contains("difficult") || 
                   lowerContent.contains("hard") || lowerContent.contains("struggle")) {
            moodAnalysis = "Challenging";
            positivityScore = 0.3;
        }
        
        // Basic summary
        String summary = "Daily reflection entry";
        if (content.length() > 50) {
            summary = content.substring(0, Math.min(100, content.length())) + "...";
        }
        
        return new DiaryAnalysisResponse(
            skills,
            weaknesses,
            moodAnalysis,
            summary,
            positivityScore,
            tags
        );
    }
}
