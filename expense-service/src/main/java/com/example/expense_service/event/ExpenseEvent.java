package com.example.expense_service.event;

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
    
    // Factory methods for different event types
    public static ExpenseEvent expenseCreated(Long userId, BigDecimal amount, 
                                         String category, String description, 
                                         LocalDateTime expenseDate) {
        return new ExpenseEvent(
            userId, amount, category, description, expenseDate,
            LocalDateTime.now(), "EXPENSE_CREATED"
        );
    }
    
    public static ExpenseEvent expenseDeleted(Long userId, Long expenseId) {
        return new ExpenseEvent(
            userId, BigDecimal.ZERO, "Expense " + expenseId + " deleted", null,
            LocalDateTime.now(), LocalDateTime.now(), "EXPENSE_DELETED"
        );
    }
}
