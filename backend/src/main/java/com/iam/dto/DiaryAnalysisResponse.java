package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiaryAnalysisResponse {
    
    private List<String> skillsDemonstrated;
    
    private List<String> weaknessesIdentified;
    
    private String moodAnalysis;
    
    private String summary;
    
    private Double positivityScore;
    
    private List<String> suggestedTags;
}
