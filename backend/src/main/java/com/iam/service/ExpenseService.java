package com.iam.service;

import com.iam.dto.ExpenseRequest;
import com.iam.dto.ExpenseStats;
import com.iam.model.Expense;
import com.iam.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    public Expense createExpense(String userId, ExpenseRequest request) {
        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setTitle(request.getTitle());
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());
        expense.setPaymentMethod(request.getPaymentMethod());
        
        return expenseRepository.save(expense);
    }
    
    public List<Expense> getAllExpenses(String userId) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId);
    }
    
    public List<Expense> getExpensesByDateRange(String userId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }
    
    public List<Expense> getDailyExpenses(String userId, LocalDate date) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, date, date);
    }
    
    public List<Expense> getMonthlyExpenses(String userId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.with(TemporalAdjusters.lastDayOfMonth());
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }
    
    public List<Expense> getYearlyExpenses(String userId, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate);
    }
    
    public ExpenseStats getExpenseStats(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate startOfYear = LocalDate.of(today.getYear(), 1, 1);
        
        List<Expense> allExpenses = expenseRepository.findByUserIdOrderByDateDesc(userId);
        
        // Calculate totals
        Double totalToday = calculateTotal(allExpenses, today, today);
        Double totalThisWeek = calculateTotal(allExpenses, startOfWeek, today);
        Double totalThisMonth = calculateTotal(allExpenses, startOfMonth, today);
        Double totalThisYear = calculateTotal(allExpenses, startOfYear, today);
        
        // Category breakdown
        Map<String, Double> categoryBreakdown = allExpenses.stream()
            .collect(Collectors.groupingBy(
                Expense::getCategory,
                Collectors.summingDouble(Expense::getAmount)
            ));
        
        ExpenseStats stats = new ExpenseStats();
        stats.setTotalToday(totalToday);
        stats.setTotalThisWeek(totalThisWeek);
        stats.setTotalThisMonth(totalThisMonth);
        stats.setTotalThisYear(totalThisYear);
        stats.setCategoryBreakdown(categoryBreakdown);
        stats.setTotalTransactions(allExpenses.size());
        
        return stats;
    }
    
    private Double calculateTotal(List<Expense> expenses, LocalDate startDate, LocalDate endDate) {
        return expenses.stream()
            .filter(e -> !e.getDate().isBefore(startDate) && !e.getDate().isAfter(endDate))
            .mapToDouble(Expense::getAmount)
            .sum();
    }
    
    public void deleteExpense(String id, String userId) {
        expenseRepository.deleteByIdAndUserId(id, userId);
    }
    
    public Expense updateExpense(String id, String userId, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        if (!expense.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        expense.setTitle(request.getTitle());
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());
        expense.setPaymentMethod(request.getPaymentMethod());
        
        return expenseRepository.save(expense);
    }
}

