package com.example.analytics_service.service;

import com.example.analytics_service.entity.Analytics;
import com.example.analytics_service.entity.CategoryAnalytics;
import com.example.analytics_service.repository.AnalyticsRepository;
import com.example.analytics_service.repository.CategoryAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Autowired
    private CategoryAnalyticsRepository categoryAnalyticsRepository;

    // Get monthly analytics for user
    public Map<String, Object> getMonthlyAnalytics(Long userId, YearMonth monthYear) {
        Optional<Analytics> analytics = analyticsRepository.findByUserIdAndMonthYear(userId, monthYear);
        
        if (!analytics.isPresent()) {
            return createEmptyAnalytics();
        }

        Analytics data = analytics.get();
        List<CategoryAnalytics> categoryData = categoryAnalyticsRepository
                .findByUserIdAndMonthYearOrderByTotalSpentDesc(userId, monthYear);

        Map<String, Object> result = new HashMap<>();
        result.put("userId", data.getUserId());
        result.put("monthYear", data.getMonthYear().toString());
        result.put("totalSpent", data.getTotalSpent());
        result.put("expenseCount", data.getExpenseCount());
        result.put("averageExpense", data.getAverageExpense());
        result.put("topCategory", data.getTopCategory());
        result.put("categories", categoryData);

        return result;
    }

    // Get yearly summary
    public Map<String, Object> getYearlySummary(Long userId, int year) {
        YearMonth start = YearMonth.of(year, 1);
        YearMonth end = YearMonth.of(year, 12);
        
        List<Analytics> yearlyData = analyticsRepository.findByUserIdOrderByMonthYearDesc(userId)
                .stream()
                .filter(a -> !a.getMonthYear().isBefore(start) && !a.getMonthYear().isAfter(end))
                .collect(Collectors.toList());

        BigDecimal totalYearlySpent = yearlyData.stream()
                .map(Analytics::getTotalSpent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalExpenses = yearlyData.stream()
                .mapToInt(Analytics::getExpenseCount)
                .sum();

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("year", year);
        result.put("totalSpent", totalYearlySpent);
        result.put("totalExpenses", totalExpenses);
        result.put("averageMonthlySpending", totalYearlySpent.divide(BigDecimal.valueOf(12), 2, BigDecimal.ROUND_HALF_UP));
        result.put("monthlyBreakdown", yearlyData);

        return result;
    }

    // Get all-time analytics
    public Map<String, Object> getAllTimeAnalytics(Long userId) {
        BigDecimal totalSpent = analyticsRepository.getTotalSpentByUser(userId);
        BigDecimal averageMonthly = analyticsRepository.getAverageMonthlySpending(userId);
        Optional<Analytics> highestMonth = analyticsRepository.getHighestSpendingMonth(userId);
        
        // Get top categories all time
        List<Object[]> categoryTotals = categoryAnalyticsRepository.getCategoryTotals(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("totalSpent", totalSpent);
        result.put("averageMonthlySpending", averageMonthly);
        result.put("highestSpendingMonth", highestMonth.orElse(null));
        result.put("topCategories", categoryTotals);

        return result;
    }

    // Get spending trends
    public Map<String, Object> getSpendingTrends(Long userId, int months) {
        List<Analytics> recentMonths = analyticsRepository.findTop12ByUserIdOrderByMonthYearDesc(userId)
                .stream()
                .limit(months)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("trends", recentMonths);
        result.put("averageSpending", recentMonths.stream()
                .map(Analytics::getTotalSpent)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(recentMonths.size()), 2, BigDecimal.ROUND_HALF_UP));

        return result;
    }

    private Map<String, Object> createEmptyAnalytics() {
        Map<String, Object> empty = new HashMap<>();
        empty.put("totalSpent", BigDecimal.ZERO);
        empty.put("expenseCount", 0);
        empty.put("averageExpense", BigDecimal.ZERO);
        empty.put("topCategory", "N/A");
        empty.put("categories", List.of());
        return empty;
    }
}
