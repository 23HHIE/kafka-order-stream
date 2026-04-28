package com.example.producer.controller;

import com.example.producer.simulator.InventorySimulator;
import com.example.producer.simulator.OrderSimulator;
import com.example.producer.simulator.PaymentSimulator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final OrderSimulator orderSimulator;
    private final InventorySimulator inventorySimulator;
    private final PaymentSimulator paymentSimulator;

    @PostMapping("/order")
    public ResponseEntity<String> triggerOrder() {
        orderSimulator.simulate();
        return ResponseEntity.ok("Order event published");
    }

    @PostMapping("/inventory")
    public ResponseEntity<String> triggerInventory() {
        inventorySimulator.simulate();
        return ResponseEntity.ok("Inventory event published");
    }

    @PostMapping("/payment")
    public ResponseEntity<String> triggerPayment() {
        paymentSimulator.simulate();
        return ResponseEntity.ok("Payment event published");
    }
}
