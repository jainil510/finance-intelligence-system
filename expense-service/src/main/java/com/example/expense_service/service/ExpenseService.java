package com.example.expense_service.service;

import com.example.expense_service.client.UserServiceClient;
import com.example.expense_service.dto.CreateExpenseRequest;
import com.example.expense_service.dto.ExpenseResponse;
import com.example.expense_service.entity.Expense;
import com.example.expense_service.exception.ExpenseNotFoundException;
import com.example.expense_service.exception.UnauthorizedAccessException;
import com.example.expense_service.repository.ExpenseRepository;
import com.example.expense_service.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseService.class);

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserServiceClient userServiceClient;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    public ExpenseResponse createExpense(CreateExpenseRequest request, String token) {
        logger.info("Creating expense for user with token");
        String userEmail = jwtUtil.extractEmail(token);
        Long userId = extractUserIdFromEmail(userEmail);
        
        logger.info("Creating expense for user: {}, amount: {}, category: {}", userId, request.getAmount(), request.getCategory());
        
        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDateTime.now());
        
        Expense savedExpense = expenseRepository.save(expense);
        logger.info("Expense created successfully with ID: {}", savedExpense.getId());
        
        kafkaProducerService.publishExpenseCreated(
            userId,
            savedExpense.getAmount(),
            savedExpense.getCategory(),
            savedExpense.getDescription(),
            savedExpense.getExpenseDate()
        );
        
        return convertToResponse(savedExpense);
    }

    public List<ExpenseResponse> getUserExpenses(String token) {
        String userEmail = jwtUtil.extractEmail(token);
        Long userId = extractUserIdFromEmail(userEmail);
        
        List<Expense> expenses = expenseRepository.findByUserId(userId);
        
        return expenses.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public void deleteExpense(Long expenseId, String token) {
        logger.info("Attempting to delete expense with ID: {}", expenseId);
        String userEmail = jwtUtil.extractEmail(token);
        Long userId = extractUserIdFromEmail(userEmail);
        
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ExpenseNotFoundException("Expense not found"));
        
        if (!expense.getUserId().equals(userId)) {
            logger.warn("User {} attempted to delete expense {} belonging to user {}", userId, expenseId, expense.getUserId());
            throw new UnauthorizedAccessException("You can only delete your own expenses");
        }
        
        expenseRepository.deleteById(expenseId);
        logger.info("Expense {} deleted successfully by user {}", expenseId, userId);
        
        kafkaProducerService.publishExpenseDeleted(userId, expenseId);
    }

    public ExpenseResponse getExpenseById(Long expenseId, String token) {
        String userEmail = jwtUtil.extractEmail(token);
        Long userId = extractUserIdFromEmail(userEmail);
        
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ExpenseNotFoundException("Expense not found or access denied"));
        
        return convertToResponse(expense);
    }

    private ExpenseResponse convertToResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getUserId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDescription(),
                expense.getExpenseDate(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }

    private Long extractUserIdFromEmail(String email) {
        try {
            Long userId = userServiceClient.getUserIdByEmail(email);
            if (userId == null) {
                throw new RuntimeException("User not found with email: " + email);
            }
            return userId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user ID from email: " + email, e);
        }
    }
}
