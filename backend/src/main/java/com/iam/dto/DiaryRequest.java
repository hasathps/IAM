package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiaryRequest {
    
    private LocalDate date;
    
    private String title;
    
    private String content; // Diary text with emojis
    
    private List<String> photoUrls; // URLs of uploaded photos
    
    private String emoji; // Main emoji for the day
    
    private List<String> tags; // User-defined tags
}
