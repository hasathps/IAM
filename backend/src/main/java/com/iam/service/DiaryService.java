package com.iam.service;

import com.iam.dto.DiaryAnalysisResponse;
import com.iam.dto.DiaryRequest;
import com.iam.dto.DiaryStats;
import com.iam.model.DiaryEntry;
import com.iam.repository.DiaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DiaryService {
    
    @Autowired
    private DiaryRepository diaryRepository;
    
    @Autowired
    private AIDiaryAnalysisService aiAnalysisService;
    
    public DiaryEntry createDiaryEntry(String userId, DiaryRequest request) {
        // Always create a new entry - allow multiple entries per date
        DiaryEntry entry = new DiaryEntry();
        entry.setUserId(userId);
        entry.setDate(request.getDate());
        entry.setTitle(request.getTitle());
        entry.setContent(request.getContent());
        entry.setPhotoUrls(request.getPhotoUrls());
        entry.setEmoji(request.getEmoji());
        entry.setTags(request.getTags());
        
        // Perform AI analysis
        if (request.getContent() != null && !request.getContent().trim().isEmpty()) {
            DiaryAnalysisResponse analysis = aiAnalysisService.analyzeDiaryEntry(request.getContent());
            
            entry.setSkillsDemonstrated(analysis.getSkillsDemonstrated());
            entry.setWeaknessesIdentified(analysis.getWeaknessesIdentified());
            entry.setMoodAnalysis(analysis.getMoodAnalysis());
            entry.setSummary(analysis.getSummary());
            entry.setPositivityScore(analysis.getPositivityScore());
            
            // Merge AI suggested tags with user tags
            Set<String> allTags = new HashSet<>();
            if (entry.getTags() != null) {
                allTags.addAll(entry.getTags());
            }
            if (analysis.getSuggestedTags() != null) {
                allTags.addAll(analysis.getSuggestedTags());
            }
            entry.setTags(new ArrayList<>(allTags));
        }
        
        return diaryRepository.save(entry);
    }
    
    public List<DiaryEntry> getAllDiaryEntries(String userId) {
        return diaryRepository.findByUserIdOrderByDateDesc(userId);
    }
    
    public List<DiaryEntry> getDiaryEntriesByDateRange(String userId, LocalDate startDate, LocalDate endDate) {
        return diaryRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }
    
    public Optional<DiaryEntry> getDiaryEntryByDate(String userId, LocalDate date) {
        return diaryRepository.findByUserIdAndDate(userId, date);
    }
    
    public List<DiaryEntry> getDiaryEntriesByDate(String userId, LocalDate date) {
        return diaryRepository.findByUserIdAndDateOrderByCreatedAtDesc(userId, date);
    }
    
    public DiaryEntry updateDiaryEntry(String userId, String entryId, DiaryRequest request) {
        Optional<DiaryEntry> existingEntry = diaryRepository.findById(entryId);
        
        if (existingEntry.isPresent() && existingEntry.get().getUserId().equals(userId)) {
            DiaryEntry entry = existingEntry.get();
            
            entry.setTitle(request.getTitle());
            entry.setContent(request.getContent());
            entry.setPhotoUrls(request.getPhotoUrls());
            entry.setEmoji(request.getEmoji());
            entry.setTags(request.getTags());
            
            // Re-analyze if content changed
            if (request.getContent() != null && !request.getContent().trim().isEmpty()) {
                DiaryAnalysisResponse analysis = aiAnalysisService.analyzeDiaryEntry(request.getContent());
                
                entry.setSkillsDemonstrated(analysis.getSkillsDemonstrated());
                entry.setWeaknessesIdentified(analysis.getWeaknessesIdentified());
                entry.setMoodAnalysis(analysis.getMoodAnalysis());
                entry.setSummary(analysis.getSummary());
                entry.setPositivityScore(analysis.getPositivityScore());
                
                // Merge tags
                Set<String> allTags = new HashSet<>();
                if (entry.getTags() != null) {
                    allTags.addAll(entry.getTags());
                }
                if (analysis.getSuggestedTags() != null) {
                    allTags.addAll(analysis.getSuggestedTags());
                }
                entry.setTags(new ArrayList<>(allTags));
            }
            
            return diaryRepository.save(entry);
        }
        
        throw new RuntimeException("Diary entry not found or access denied");
    }
    
    public void deleteDiaryEntry(String userId, String entryId) {
        diaryRepository.deleteByIdAndUserId(entryId, userId);
    }
    
    public DiaryStats getDiaryStats(String userId) {
        List<DiaryEntry> allEntries = diaryRepository.findByUserIdOrderByDateDesc(userId);
        
        long totalEntries = allEntries.size();
        
        // Calculate current streak
        long currentStreak = calculateCurrentStreak(allEntries);
        
        // Calculate this month's entries
        LocalDate startOfMonth = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        long thisMonthEntries = diaryRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startOfMonth, endOfMonth).size();
        
        // Calculate average positivity score
        Double averagePositivityScore = allEntries.stream()
            .filter(entry -> entry.getPositivityScore() != null)
            .mapToDouble(DiaryEntry::getPositivityScore)
            .average()
            .orElse(0.0);
        
        // Get top skills and weaknesses
        List<String> topSkills = getTopItems(allEntries, entry -> entry.getSkillsDemonstrated());
        List<String> topWeaknesses = getTopItems(allEntries, entry -> entry.getWeaknessesIdentified());
        
        // Mood distribution
        Map<String, Long> moodDistribution = allEntries.stream()
            .filter(entry -> entry.getMoodAnalysis() != null)
            .collect(Collectors.groupingBy(
                DiaryEntry::getMoodAnalysis,
                Collectors.counting()
            ));
        
        // Recent entry dates
        List<LocalDate> recentEntryDates = allEntries.stream()
            .map(DiaryEntry::getDate)
            .limit(10)
            .collect(Collectors.toList());
        
        return new DiaryStats(
            totalEntries,
            currentStreak,
            thisMonthEntries,
            averagePositivityScore,
            topSkills,
            topWeaknesses,
            moodDistribution,
            recentEntryDates
        );
    }
    
    private long calculateCurrentStreak(List<DiaryEntry> entries) {
        if (entries.isEmpty()) return 0;
        
        // Sort entries by date descending
        List<DiaryEntry> sortedEntries = entries.stream()
            .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
            .collect(Collectors.toList());
        
        long streak = 0;
        LocalDate currentDate = LocalDate.now();
        
        for (DiaryEntry entry : sortedEntries) {
            if (entry.getDate().equals(currentDate) || entry.getDate().equals(currentDate.minusDays(streak))) {
                streak++;
                currentDate = entry.getDate().minusDays(1);
            } else {
                break;
            }
        }
        
        return streak;
    }
    
    private List<String> getTopItems(List<DiaryEntry> entries, java.util.function.Function<DiaryEntry, List<String>> extractor) {
        return entries.stream()
            .map(extractor)
            .filter(Objects::nonNull)
            .flatMap(List::stream)
            .collect(Collectors.groupingBy(
                item -> item,
                Collectors.counting()
            ))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(5)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}
