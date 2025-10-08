package com.iam.model;

public enum ExpenseCategory {
    FOOD("Food & Dining"),
    TRANSPORTATION("Transportation"),
    SHOPPING("Shopping"),
    ENTERTAINMENT("Entertainment"),
    UTILITIES("Utilities"),
    HEALTHCARE("Healthcare"),
    EDUCATION("Education"),
    RENT("Rent/Housing"),
    INSURANCE("Insurance"),
    SAVINGS("Savings"),
    OTHER("Other");
    
    private final String displayName;
    
    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

