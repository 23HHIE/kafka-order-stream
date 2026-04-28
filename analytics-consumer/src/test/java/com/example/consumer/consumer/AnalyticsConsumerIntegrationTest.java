package com.example.consumer.consumer;

import com.example.consumer.entity.OrderAnalytics;
import com.example.consumer.model.OrderEvent;
import com.example.consumer.repository.OrderAnalyticsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(
    partitions = 1,
    topics = {"order-events", "order-events-dlt"}
)
@TestPropertySource(properties = {
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.consumer.auto-offset-reset=earliest",
    "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
    "spring.kafka.producer.properties.spring.json.type.mapping=order:com.example.consumer.model.OrderEvent",
    "spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer",
    "spring.kafka.consumer.properties.spring.json.trusted.packages=com.example.consumer.model",
    "spring.kafka.consumer.properties.spring.json.type.mapping=order:com.example.consumer.model.OrderEvent",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class AnalyticsConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Autowired
    private OrderAnalyticsRepository orderAnalyticsRepository;

    @Test
    void whenOrderEventPublished_thenSavedToDatabase() {
        OrderEvent event = new OrderEvent();
        event.setOrderId(UUID.randomUUID().toString());
        event.setCustomerId(UUID.randomUUID().toString());
        event.setProduct("Laptop Pro 15");
        event.setQuantity(1);
        event.setTotalAmount(1299.99);
        event.setStatus("CREATED");
        event.setTimestamp(Instant.now());

        kafkaTemplate.send("order-events", event.getOrderId(), event);

        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            assertThat(orderAnalyticsRepository.count()).isGreaterThan(0);
            OrderAnalytics saved = orderAnalyticsRepository.findAll().get(0);
            assertThat(saved.getOrderId()).isEqualTo(event.getOrderId());
            assertThat(saved.getProduct()).isEqualTo("Laptop Pro 15");
        });
    }
}
