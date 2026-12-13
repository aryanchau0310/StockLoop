package com.stockloop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.InventoryMovement;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, Long> {

    List<InventoryMovement> findByInventory_IdOrderByCreatedAtDesc(Long inventoryId);

    List<InventoryMovement> findByTransfer_Id(Long transferId);
}