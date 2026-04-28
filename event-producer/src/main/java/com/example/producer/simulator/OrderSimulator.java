package com.example.producer.simulator;

import com.example.producer.model.OrderEvent;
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
public class OrderSimulator {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final Random random = new Random();

    private static final List<String> PRODUCTS = List.of(
        "Laptop Pro 15", "Wireless Mouse", "USB-C Hub", "Mechanical Keyboard", "Monitor 27\""
    );
    private static final List<Double> PRICES = List.of(1299.99, 29.99, 49.99, 89.99, 349.99);

    @Scheduled(fixedRate = 2000)
    public void simulate() {
        int productIndex = random.nextInt(PRODUCTS.size());
        int quantity = random.nextInt(3) + 1;
        double price = PRICES.get(productIndex);

        OrderEvent event = OrderEvent.builder()
            .orderId(UUID.randomUUID().toString())
            .customerId(UUID.randomUUID().toString())
            .product(PRODUCTS.get(productIndex))
            .quantity(quantity)
            .totalAmount(price * quantity)
            .status("CREATED")
            .timestamp(Instant.now())
            .build();

        kafkaTemplate.send("order-events", event.getOrderId(), event);
        log.info("Published order event: orderId={}, product={}", event.getOrderId(), event.getProduct());
    }
}
