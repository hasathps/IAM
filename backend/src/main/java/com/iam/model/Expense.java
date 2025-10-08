package com.iam.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "expenses")
public class Expense {
    
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private String title;
    
    private String description;
    
    private Double amount;
    
    private String category;
    
    private LocalDate date;
    
    private String paymentMethod;
    
    @CreatedDate
    private LocalDateTime createdAt;
}

