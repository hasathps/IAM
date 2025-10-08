package com.iam.controller;

import com.iam.dto.ExpenseRequest;
import com.iam.dto.ExpenseStats;
import com.iam.model.Expense;
import com.iam.security.UserDetailsImpl;
import com.iam.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    
    @Autowired
    private ExpenseService expenseService;
    
    @PostMapping
    public ResponseEntity<Expense> createExpense(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody ExpenseRequest request) {
        Expense expense = expenseService.createExpense(userDetails.getId(), request);
        return ResponseEntity.ok(expense);
    }
    
    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<Expense> expenses = expenseService.getAllExpenses(userDetails.getId());
        return ResponseEntity.ok(expenses);
    }
    
    @GetMapping("/daily")
    public ResponseEntity<List<Expense>> getDailyExpenses(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Expense> expenses = expenseService.getDailyExpenses(userDetails.getId(), date);
        return ResponseEntity.ok(expenses);
    }
    
    @GetMapping("/monthly")
    public ResponseEntity<List<Expense>> getMonthlyExpenses(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam int year,
            @RequestParam int month) {
        List<Expense> expenses = expenseService.getMonthlyExpenses(userDetails.getId(), year, month);
        return ResponseEntity.ok(expenses);
    }
    
    @GetMapping("/yearly")
    public ResponseEntity<List<Expense>> getYearlyExpenses(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam int year) {
        List<Expense> expenses = expenseService.getYearlyExpenses(userDetails.getId(), year);
        return ResponseEntity.ok(expenses);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ExpenseStats> getExpenseStats(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        ExpenseStats stats = expenseService.getExpenseStats(userDetails.getId());
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/range")
    public ResponseEntity<List<Expense>> getExpensesByRange(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<Expense> expenses = expenseService.getExpensesByDateRange(userDetails.getId(), startDate, endDate);
        return ResponseEntity.ok(expenses);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @Valid @RequestBody ExpenseRequest request) {
        Expense expense = expenseService.updateExpense(id, userDetails.getId(), request);
        return ResponseEntity.ok(expense);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id) {
        expenseService.deleteExpense(id, userDetails.getId());
        return ResponseEntity.ok(new com.iam.dto.MessageResponse("Expense deleted successfully"));
    }
}

