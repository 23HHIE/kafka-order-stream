package com.example.consumer.repository;

import com.example.consumer.entity.OrderAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.List;

public interface OrderAnalyticsRepository extends JpaRepository<OrderAnalytics, Long> {
    @Query("SELECT o FROM OrderAnalytics o WHERE o.receivedAt >= :since ORDER BY o.receivedAt DESC")
    List<OrderAnalytics> findRecentOrders(Instant since);

    long countByReceivedAtAfter(Instant since);
}
