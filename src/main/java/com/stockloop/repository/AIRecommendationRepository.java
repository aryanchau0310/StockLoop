package com.stockloop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.AIRecommendation;

public interface AIRecommendationRepository
        extends JpaRepository<AIRecommendation, Long> {

    List<AIRecommendation> findByInventory_IdOrderByCreatedAtDesc(Long inventoryId);
}