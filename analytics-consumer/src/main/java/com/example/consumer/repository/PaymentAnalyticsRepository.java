package com.example.consumer.repository;

import com.example.consumer.entity.PaymentAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface PaymentAnalyticsRepository extends JpaRepository<PaymentAnalytics, Long> {
    List<PaymentAnalytics> findByReceivedAtAfter(Instant since);
    long countByStatusAndReceivedAtAfter(String status, Instant since);
}
