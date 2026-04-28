package com.example.producer.simulator;

import com.example.producer.model.OrderEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderSimulatorTest {

    @Mock
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @InjectMocks
    private OrderSimulator orderSimulator;

    @Test
    void simulate_sendsOrderEventToKafka() {
        orderSimulator.simulate();

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<OrderEvent> valueCaptor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(kafkaTemplate).send(eq("order-events"), keyCaptor.capture(), valueCaptor.capture());

        OrderEvent event = valueCaptor.getValue();
        assertThat(event.getOrderId()).isNotNull();
        assertThat(event.getQuantity()).isGreaterThan(0);
        assertThat(event.getTotalAmount()).isGreaterThan(0);
        assertThat(event.getStatus()).isEqualTo("CREATED");
        assertThat(event.getTimestamp()).isNotNull();
    }
}
