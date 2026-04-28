package com.example.consumer.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
public class InventoryEvent {
    private String productId;
    private String productName;
    private int quantityChange;
    private int currentStock;
    private Instant timestamp;
}
