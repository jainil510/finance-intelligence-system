package com.example.analytics_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ExpenseEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    private BigDecimal amount;
    private String category;
    private String description;
    private LocalDateTime expenseDate;
    private LocalDateTime eventTimestamp;
    private String eventType; // "EXPENSE_CREATED", "EXPENSE_UPDATED", "EXPENSE_DELETED"
}
