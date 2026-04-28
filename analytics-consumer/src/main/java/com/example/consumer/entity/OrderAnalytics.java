package com.example.consumer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "order_analytics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderAnalytics {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderId;
    private String product;
    private int quantity;
    private double totalAmount;
    private Instant receivedAt;
}
