package com.iam.repository;

import com.iam.model.Expense;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends MongoRepository<Expense, String> {
    
    List<Expense> findByUserIdOrderByDateDesc(String userId);
    
    List<Expense> findByUserIdAndDateBetweenOrderByDateDesc(String userId, LocalDate startDate, LocalDate endDate);
    
    List<Expense> findByUserIdAndCategory(String userId, String category);
    
    @Query("{ 'userId': ?0, 'date': { $gte: ?1, $lte: ?2 } }")
    List<Expense> findExpensesByUserAndDateRange(String userId, LocalDate startDate, LocalDate endDate);
    
    void deleteByIdAndUserId(String id, String userId);
}

