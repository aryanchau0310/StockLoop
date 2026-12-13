
package com.stockloop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.Offer;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findBySellerShop_IdOrderByCreatedAtDesc(Long shopId);

    List<Offer> findByBuyerShop_IdOrderByCreatedAtDesc(Long shopId);

    Optional<Offer> findByIdAndSellerShop_Id(Long id, Long shopId);

    Optional<Offer> findByIdAndBuyerShop_Id(Long id, Long shopId);
}
