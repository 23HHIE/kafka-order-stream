package com.example.consumer.repository;

import com.example.consumer.entity.InventorySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InventorySnapshotRepository extends JpaRepository<InventorySnapshot, Long> {
    Optional<InventorySnapshot> findTopByProductIdOrderByUpdatedAtDesc(String productId);
}
