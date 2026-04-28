package com.example.producer.simulator;

import com.example.producer.model.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentSimulator {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final Random random = new Random();

    // Weighted: 80% PAID, 15% FAILED, 5% PENDING
    private static final List<String> STATUSES = List.of(
        "PAID", "PAID", "PAID", "PAID", "PAID", "PAID", "PAID", "PAID",
        "FAILED", "FAILED", "FAILED",
        "PENDING"
    );

    @Scheduled(fixedRate = 2500)
    public void simulate() {
        String orderId = UUID.randomUUID().toString();
        double amount = 10 + random.nextDouble() * 490;

        PaymentEvent event = PaymentEvent.builder()
            .paymentId(UUID.randomUUID().toString())
            .orderId(orderId)
            .amount(Math.round(amount * 100.0) / 100.0)
            .status(STATUSES.get(random.nextInt(STATUSES.size())))
            .timestamp(Instant.now())
            .build();

        kafkaTemplate.send("payment-events", orderId, event);
        log.info("Published payment event: orderId={}, status={}", orderId, event.getStatus());
    }
}
