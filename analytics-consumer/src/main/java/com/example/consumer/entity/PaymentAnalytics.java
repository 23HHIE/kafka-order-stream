package com.example.consumer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "payment_analytics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAnalytics {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String paymentId;
    private String orderId;
    private double amount;
    private String status;
    private Instant receivedAt;
}
