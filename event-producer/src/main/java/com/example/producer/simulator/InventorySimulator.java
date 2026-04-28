package com.example.producer.simulator;

import com.example.producer.model.InventoryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventorySimulator {

    private final KafkaTemplate<String, InventoryEvent> kafkaTemplate;
    private final Random random = new Random();

    private static final List<String> PRODUCT_NAMES = List.of(
        "Laptop Pro 15", "Wireless Mouse", "USB-C Hub", "Mechanical Keyboard", "Monitor 27\""
    );
    private final Map<String, Integer> stockLevels = new ConcurrentHashMap<>(Map.of(
        "prod-001", 100, "prod-002", 200, "prod-003", 150, "prod-004", 80, "prod-005", 60
    ));
    private final List<String> productIds = List.of(
        "prod-001", "prod-002", "prod-003", "prod-004", "prod-005"
    );

    @Scheduled(fixedRate = 3000)
    public void simulate() {
        int index = random.nextInt(productIds.size());
        String productId = productIds.get(index);
        int change = -(random.nextInt(5) + 1);

        int newStock = stockLevels.merge(productId, change, Integer::sum);
        if (newStock < 0) {
            stockLevels.put(productId, 50);
            return;
        }

        InventoryEvent event = InventoryEvent.builder()
            .productId(productId)
            .productName(PRODUCT_NAMES.get(index))
            .quantityChange(change)
            .currentStock(newStock)
            .timestamp(Instant.now())
            .build();

        kafkaTemplate.send("inventory-events", productId, event);
        log.info("Published inventory event: productId={}, stock={}", productId, newStock);
    }
}
