package com.iam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseStats {
    private Double totalToday;
    private Double totalThisWeek;
    private Double totalThisMonth;
    private Double totalThisYear;
    private Map<String, Double> categoryBreakdown;
    private Integer totalTransactions;
}

