package com.example.consumer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
public class PaymentEvent {
    private String paymentId;
    private String orderId;
    private double amount;
    private String status;
    private Instant timestamp;
}
