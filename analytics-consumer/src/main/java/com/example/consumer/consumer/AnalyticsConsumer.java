package com.example.consumer.consumer;

import com.example.consumer.entity.InventorySnapshot;
import com.example.consumer.entity.OrderAnalytics;
import com.example.consumer.entity.PaymentAnalytics;
import com.example.consumer.model.InventoryEvent;
import com.example.consumer.model.OrderEvent;
import com.example.consumer.model.PaymentEvent;
import com.example.consumer.repository.InventorySnapshotRepository;
import com.example.consumer.repository.OrderAnalyticsRepository;
import com.example.consumer.repository.PaymentAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsConsumer {

    private final OrderAnalyticsRepository orderRepo;
    private final InventorySnapshotRepository inventoryRepo;
    private final PaymentAnalyticsRepository paymentRepo;

    @RetryableTopic(
        attempts = "3",
        backoff = @Backoff(delay = 1000, multiplier = 2),
        dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "order-events", groupId = "analytics-group")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Analytics: received order event orderId={}", event.getOrderId());
        OrderAnalytics record = OrderAnalytics.builder()
            .orderId(event.getOrderId())
            .product(event.getProduct())
            .quantity(event.getQuantity())
            .totalAmount(event.getTotalAmount())
            .receivedAt(Instant.now())
            .build();
        orderRepo.save(record);
    }

    @RetryableTopic(
        attempts = "3",
        backoff = @Backoff(delay = 1000, multiplier = 2),
        dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "inventory-events", groupId = "analytics-group")
    public void consumeInventoryEvent(InventoryEvent event) {
        log.info("Analytics: received inventory event productId={}", event.getProductId());
        InventorySnapshot snapshot = InventorySnapshot.builder()
            .productId(event.getProductId())
            .productName(event.getProductName())
            .currentStock(event.getCurrentStock())
            .updatedAt(Instant.now())
            .build();
        inventoryRepo.save(snapshot);
    }

    @RetryableTopic(
        attempts = "3",
        backoff = @Backoff(delay = 1000, multiplier = 2),
        dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "payment-events", groupId = "analytics-group")
    public void consumePaymentEvent(PaymentEvent event) {
        log.info("Analytics: received payment event paymentId={}", event.getPaymentId());
        PaymentAnalytics record = PaymentAnalytics.builder()
            .paymentId(event.getPaymentId())
            .orderId(event.getOrderId())
            .amount(event.getAmount())
            .status(event.getStatus())
            .receivedAt(Instant.now())
            .build();
        paymentRepo.save(record);
    }
}
