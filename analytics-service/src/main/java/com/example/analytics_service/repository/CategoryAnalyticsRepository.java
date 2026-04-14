package com.example.analytics_service.repository;

import com.example.analytics_service.entity.CategoryAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryAnalyticsRepository extends JpaRepository<CategoryAnalytics, Long> {
    
    // Find category analytics by user, month, and category
    Optional<CategoryAnalytics> findByUserIdAndMonthYearAndCategory(Long userId, YearMonth monthYear, String category);
    
    // Get all categories for a user in a month
    List<CategoryAnalytics> findByUserIdAndMonthYearOrderByTotalSpentDesc(Long userId, YearMonth monthYear);
    
    // Get top category for a user in a month
    @Query("SELECT ca FROM CategoryAnalytics ca WHERE ca.userId = :userId AND ca.monthYear = :monthYear ORDER BY ca.totalSpent DESC LIMIT 1")
    Optional<CategoryAnalytics> getTopCategory(@Param("userId") Long userId, @Param("monthYear") YearMonth monthYear);
    
    // Get category spending for last N months
    List<CategoryAnalytics> findTop12ByUserIdOrderByMonthYearDesc(Long userId);
    
    // Get total spent by category for all time
    @Query("SELECT ca.category, COALESCE(SUM(ca.totalSpent), 0) FROM CategoryAnalytics ca WHERE ca.userId = :userId GROUP BY ca.category ORDER BY SUM(ca.totalSpent) DESC")
    List<Object[]> getCategoryTotals(@Param("userId") Long userId);
    
    // Delete category analytics for a specific month
    void deleteByUserIdAndMonthYear(Long userId, YearMonth monthYear);
}
