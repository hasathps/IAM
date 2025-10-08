package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiaryStats {
    
    private long totalEntries;
    
    private long currentStreak;
    
    private long thisMonthEntries;
    
    private Double averagePositivityScore;
    
    private List<String> topSkills;
    
    private List<String> topWeaknesses;
    
    private Map<String, Long> moodDistribution;
    
    private List<LocalDate> recentEntryDates;
}
