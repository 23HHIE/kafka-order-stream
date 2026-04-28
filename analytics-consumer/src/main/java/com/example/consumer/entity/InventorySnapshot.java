package com.example.consumer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "inventory_snapshot")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventorySnapshot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private String productName;
    private int currentStock;
    private Instant updatedAt;
}
