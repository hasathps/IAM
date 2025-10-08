package com.iam.repository;

import com.iam.model.DiaryEntry;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DiaryRepository extends MongoRepository<DiaryEntry, String> {
    
    List<DiaryEntry> findByUserIdOrderByDateDesc(String userId);
    
    List<DiaryEntry> findByUserIdAndDateBetweenOrderByDateDesc(String userId, LocalDate startDate, LocalDate endDate);
    
    Optional<DiaryEntry> findByUserIdAndDate(String userId, LocalDate date);
    
    List<DiaryEntry> findByUserIdAndDateOrderByCreatedAtDesc(String userId, LocalDate date);
    
    @Query("{'userId': ?0, 'date': ?1}")
    List<DiaryEntry> findDailyEntries(String userId, LocalDate date);
    
    void deleteByIdAndUserId(String id, String userId);
    
    long countByUserId(String userId);
    
    @Query("{'userId': ?0, 'date': {$gte: ?1, $lte: ?2}}")
    List<DiaryEntry> findEntriesInDateRange(String userId, LocalDate startDate, LocalDate endDate);
}
