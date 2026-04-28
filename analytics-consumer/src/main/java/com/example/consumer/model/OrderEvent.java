package com.example.consumer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
public class OrderEvent {
    private String orderId;
    private String customerId;
    private String product;
    private int quantity;
    private double totalAmount;
    private String status;
    private Instant timestamp;
}
