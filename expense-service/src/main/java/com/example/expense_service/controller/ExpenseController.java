package com.example.expense_service.controller;

import com.example.expense_service.dto.CreateExpenseRequest;
import com.example.expense_service.dto.ExpenseResponse;
import com.example.expense_service.service.ExpenseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@RequestBody CreateExpenseRequest request, 
                                                  HttpServletRequest httpRequest) {
        String token = extractTokenFromRequest(httpRequest);
        ExpenseResponse response = expenseService.createExpense(request, token);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getUserExpenses(HttpServletRequest httpRequest) {
        String token = extractTokenFromRequest(httpRequest);
        List<ExpenseResponse> expenses = expenseService.getUserExpenses(token);
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(@PathVariable Long id, 
                                                   HttpServletRequest httpRequest) {
        String token = extractTokenFromRequest(httpRequest);
        ExpenseResponse expense = expenseService.getExpenseById(id, token);
        return ResponseEntity.ok(expense);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id, 
                                          HttpServletRequest httpRequest) {
        String token = extractTokenFromRequest(httpRequest);
        expenseService.deleteExpense(id, token);
        return ResponseEntity.noContent().build();
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        throw new RuntimeException("Missing or invalid Authorization header");
    }
}
