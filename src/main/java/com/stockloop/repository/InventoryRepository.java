package com.stockloop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.stockloop.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByShop_Id(Long shopId);

    Optional<Inventory> findByIdAndShop_Id(Long id, Long shopId);

    List<Inventory> findByProduct_Id(Long productId);

    List<Inventory> findBySurplusQuantityGreaterThan(Integer quantity);
    
    List<Inventory> findByShop_IdOrderByUpdatedAtDesc(Long shopId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.id = :id")
    Optional<Inventory> findByIdForUpdate(@Param("id") Long id);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.shop.id = :shopId AND i.product.id = :productId")
    Optional<Inventory> findByShopAndProductForUpdate(
            @Param("shopId") Long shopId,
            @Param("productId") Long productId
    );
}