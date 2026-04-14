package com.example.analytics_service.controller;

import com.example.analytics_service.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/monthly/{userId}")
    public ResponseEntity<Map<String, Object>> getMonthlyAnalytics(
            @PathVariable Long userId,
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM") 
            YearMonth monthYear) {
        
        if (monthYear == null) {
            monthYear = YearMonth.now();
        }
        
        Map<String, Object> analytics = analyticsService.getMonthlyAnalytics(userId, monthYear);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/yearly/{userId}")
    public ResponseEntity<Map<String, Object>> getYearlySummary(
            @PathVariable Long userId,
            @RequestParam(required = false) Integer year) {
        
        if (year == null) {
            year = java.time.Year.now().getValue();
        }
        
        Map<String, Object> summary = analyticsService.getYearlySummary(userId, year);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/all-time/{userId}")
    public ResponseEntity<Map<String, Object>> getAllTimeAnalytics(@PathVariable Long userId) {
        Map<String, Object> analytics = analyticsService.getAllTimeAnalytics(userId);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/trends/{userId}")
    public ResponseEntity<Map<String, Object>> getSpendingTrends(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "6") int months) {
        
        Map<String, Object> trends = analyticsService.getSpendingTrends(userId, months);
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<Map<String, Object>> getDashboard(@PathVariable Long userId) {
        YearMonth currentMonth = YearMonth.now();
        int currentYear = currentMonth.getYear();
        
        Map<String, Object> dashboard = new java.util.HashMap<>();
        dashboard.put("currentMonth", analyticsService.getMonthlyAnalytics(userId, currentMonth));
        dashboard.put("yearlySummary", analyticsService.getYearlySummary(userId, currentYear));
        dashboard.put("spendingTrends", analyticsService.getSpendingTrends(userId, 6));
        dashboard.put("allTimeStats", analyticsService.getAllTimeAnalytics(userId));
        
        return ResponseEntity.ok(dashboard);
    }
}
