package com.example.analytics_service.repository;

import com.example.analytics_service.entity.Analytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalyticsRepository extends JpaRepository<Analytics, Long> {
    
    // Find analytics by user and month
    Optional<Analytics> findByUserIdAndMonthYear(Long userId, YearMonth monthYear);
    
    // Find all analytics for a user
    List<Analytics> findByUserIdOrderByMonthYearDesc(Long userId);
    
    // Get monthly spending for last N months
    List<Analytics> findTop12ByUserIdOrderByMonthYearDesc(Long userId);
    
    // Get total spending for all time
    @Query("SELECT COALESCE(SUM(a.totalSpent), 0) FROM Analytics a WHERE a.userId = :userId")
    BigDecimal getTotalSpentByUser(@Param("userId") Long userId);
    
    // Get average monthly spending
    @Query("SELECT COALESCE(AVG(a.totalSpent), 0) FROM Analytics a WHERE a.userId = :userId")
    BigDecimal getAverageMonthlySpending(@Param("userId") Long userId);
    
    // Get highest spending month
    @Query("SELECT a FROM Analytics a WHERE a.userId = :userId ORDER BY a.totalSpent DESC LIMIT 1")
    Optional<Analytics> getHighestSpendingMonth(@Param("userId") Long userId);
}
