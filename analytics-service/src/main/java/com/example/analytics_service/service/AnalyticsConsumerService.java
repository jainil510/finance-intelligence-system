package com.example.analytics_service.service;

import com.example.analytics_service.entity.Analytics;
import com.example.analytics_service.entity.CategoryAnalytics;
import com.example.analytics_service.event.ExpenseEvent;
import com.example.analytics_service.repository.AnalyticsRepository;
import com.example.analytics_service.repository.CategoryAnalyticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class AnalyticsConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsConsumerService.class);

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Autowired
    private CategoryAnalyticsRepository categoryAnalyticsRepository;

    @KafkaListener(topics = "expense-topic", groupId = "analytics-group")
    public void consumeExpenseEvent(ExpenseEvent event) {
        try {
            logger.info("Received expense event: {} for user: {}", event.getEventType(), event.getUserId());
            
            if ("EXPENSE_CREATED".equals(event.getEventType())) {
                processExpenseCreated(event);
            } else if ("EXPENSE_DELETED".equals(event.getEventType())) {
                processExpenseDeleted(event);
            }
            
        } catch (Exception e) {
            logger.error("Error processing expense event: {}", e.getMessage(), e);
        }
    }

    private void processExpenseCreated(ExpenseEvent event) {
        YearMonth monthYear = YearMonth.from(event.getExpenseDate());
        Long userId = event.getUserId();
        BigDecimal amount = event.getAmount();
        String category = event.getCategory();

        // Update monthly analytics
        updateMonthlyAnalytics(userId, monthYear, amount, category);

        // Update category analytics
        updateCategoryAnalytics(userId, monthYear, category, amount);

        logger.info("Processed expense created event for user: {}, amount: {}, category: {}", 
                   userId, amount, category);
    }

    private void processExpenseDeleted(ExpenseEvent event) {
        logger.info("Processing expense deleted event for user: {}", event.getUserId());
        // For simplicity, we'll recalculate the month's analytics
        // In production, you might want to store the deleted amount and subtract it
        recalculateMonthlyAnalytics(event.getUserId(), YearMonth.now());
    }

    private void updateMonthlyAnalytics(Long userId, YearMonth monthYear, BigDecimal amount, String category) {
        Optional<Analytics> existingAnalytics = analyticsRepository.findByUserIdAndMonthYear(userId, monthYear);
        
        Analytics analytics;
        if (existingAnalytics.isPresent()) {
            analytics = existingAnalytics.get();
            analytics.setTotalSpent(analytics.getTotalSpent().add(amount));
            analytics.setExpenseCount(analytics.getExpenseCount() + 1);
            analytics.setAverageExpense(analytics.getTotalSpent().divide(BigDecimal.valueOf(analytics.getExpenseCount()), 2, BigDecimal.ROUND_HALF_UP));
        } else {
            analytics = new Analytics();
            analytics.setUserId(userId);
            analytics.setMonthYear(monthYear);
            analytics.setTotalSpent(amount);
            analytics.setExpenseCount(1);
            analytics.setAverageExpense(amount);
        }

        // Update top category
        updateTopCategory(analytics, userId, monthYear);

        analyticsRepository.save(analytics);
    }

    private void updateCategoryAnalytics(Long userId, YearMonth monthYear, String category, BigDecimal amount) {
        Optional<CategoryAnalytics> existingCategory = categoryAnalyticsRepository
                .findByUserIdAndMonthYearAndCategory(userId, monthYear, category);

        CategoryAnalytics categoryAnalytics;
        if (existingCategory.isPresent()) {
            categoryAnalytics = existingCategory.get();
            categoryAnalytics.setTotalSpent(categoryAnalytics.getTotalSpent().add(amount));
            categoryAnalytics.setExpenseCount(categoryAnalytics.getExpenseCount() + 1);
        } else {
            categoryAnalytics = new CategoryAnalytics();
            categoryAnalytics.setUserId(userId);
            categoryAnalytics.setMonthYear(monthYear);
            categoryAnalytics.setCategory(category);
            categoryAnalytics.setTotalSpent(amount);
            categoryAnalytics.setExpenseCount(1);
        }

        categoryAnalyticsRepository.save(categoryAnalytics);
    }

    private void updateTopCategory(Analytics analytics, Long userId, YearMonth monthYear) {
        Optional<CategoryAnalytics> topCategory = categoryAnalyticsRepository.getTopCategory(userId, monthYear);
        topCategory.ifPresent(category -> analytics.setTopCategory(category.getCategory()));
    }

    private void recalculateMonthlyAnalytics(Long userId, YearMonth monthYear) {
        // This would be more complex in real implementation
        // For now, we'll just log that recalculation is needed
        logger.info("Recalculating analytics for user: {} month: {}", userId, monthYear);
    }
}
