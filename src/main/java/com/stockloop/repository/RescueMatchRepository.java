
package com.stockloop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.RescueMatch;
import com.stockloop.enums.MatchStatus;

public interface RescueMatchRepository
        extends JpaRepository<RescueMatch, Long> {

    List<RescueMatch> findByInventory_Shop_Id(Long sellerShopId);

    List<RescueMatch> findByDemand_Shop_Id(Long buyerShopId);

    List<RescueMatch> findByStatus(MatchStatus status);

    boolean existsByInventory_IdAndDemand_Id(
            Long inventoryId, Long demandId);
}
