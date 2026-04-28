package com.example.consumer.consumer;

import com.example.consumer.model.InventoryEvent;
import com.example.consumer.model.OrderEvent;
import com.example.consumer.model.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "order-events", groupId = "websocket-group")
    public void broadcastOrderEvent(OrderEvent event) {
        log.info("WebSocket: broadcasting order event orderId={}", event.getOrderId());
        messagingTemplate.convertAndSend("/topic/orders", event);
    }

    @KafkaListener(topics = "inventory-events", groupId = "websocket-group")
    public void broadcastInventoryEvent(InventoryEvent event) {
        log.info("WebSocket: broadcasting inventory event productId={}", event.getProductId());
        messagingTemplate.convertAndSend("/topic/inventory", event);
    }

    @KafkaListener(topics = "payment-events", groupId = "websocket-group")
    public void broadcastPaymentEvent(PaymentEvent event) {
        log.info("WebSocket: broadcasting payment event paymentId={}", event.getPaymentId());
        messagingTemplate.convertAndSend("/topic/payments", event);
    }
}
