package com.example.expense_service.repository;

import com.example.expense_service.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    // Find all expenses for a specific user
    List<Expense> findByUserId(Long userId);
    
    // Find expenses by user and date range
    List<Expense> findByUserIdAndExpenseDateBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    // Find a specific expense by ID and user (for authorization check)
    Optional<Expense> findByIdAndUserId(Long id, Long userId);
    
    // Delete expenses by user
    void deleteByUserId(Long userId);
    
    // Count expenses by user
    long countByUserId(Long userId);
}
