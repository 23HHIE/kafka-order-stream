package com.example.consumer.controller;

import com.example.consumer.entity.InventorySnapshot;
import com.example.consumer.entity.OrderAnalytics;
import com.example.consumer.repository.InventorySnapshotRepository;
import com.example.consumer.repository.OrderAnalyticsRepository;
import com.example.consumer.repository.PaymentAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final OrderAnalyticsRepository orderRepo;
    private final InventorySnapshotRepository inventoryRepo;
    private final PaymentAnalyticsRepository paymentRepo;

    @GetMapping("/orders/recent")
    public ResponseEntity<List<OrderAnalytics>> getRecentOrders() {
        Instant since = Instant.now().minus(1, ChronoUnit.HOURS);
        return ResponseEntity.ok(orderRepo.findRecentOrders(since));
    }

    @GetMapping("/orders/count")
    public ResponseEntity<Map<String, Long>> getOrderCount() {
        Instant since = Instant.now().minus(1, ChronoUnit.HOURS);
        long count = orderRepo.countByReceivedAtAfter(since);
        return ResponseEntity.ok(Map.of("count", count, "windowMinutes", 60L));
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<InventorySnapshot>> getInventory() {
        return ResponseEntity.ok(inventoryRepo.findAll());
    }

    @GetMapping("/payments/stats")
    public ResponseEntity<Map<String, Object>> getPaymentStats() {
        Instant since = Instant.now().minus(1, ChronoUnit.HOURS);
        long paid = paymentRepo.countByStatusAndReceivedAtAfter("PAID", since);
        long failed = paymentRepo.countByStatusAndReceivedAtAfter("FAILED", since);
        long total = paid + failed;
        double successRate = total == 0 ? 0.0 : (double) paid / total * 100;
        return ResponseEntity.ok(Map.of(
            "paidCount", paid,
            "failedCount", failed,
            "successRate", Math.round(successRate * 10.0) / 10.0
        ));
    }
}
