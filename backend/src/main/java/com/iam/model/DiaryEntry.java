package com.iam.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "diary_entries")
public class DiaryEntry {
    
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private LocalDate date;
    
    private String title;
    
    private String content; // The main diary text with emojis
    
    private List<String> photoUrls; // URLs of uploaded photos
    
    // AI Analysis Results
    private List<String> skillsDemonstrated; // Skills shown that day
    private List<String> weaknessesIdentified; // Areas for improvement
    private String moodAnalysis; // Overall mood assessment
    private String summary; // AI-generated summary of the day
    private Double positivityScore; // 0-1 score of positivity
    
    // Metadata
    private String emoji; // Main emoji for the day
    private List<String> tags; // User-defined or AI-generated tags
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
