package com.stockloop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.Shop;

public interface ShopRepository extends JpaRepository<Shop, Long> {

    Optional<Shop> findByOwner_Id(Long ownerId);

    boolean existsByOwner_Id(Long ownerId);
}