
package com.stockloop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import com.stockloop.entity.Transfer;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findBySellerShop_Id(Long sellerShopId);

    List<Transfer> findByBuyerShop_Id(Long buyerShopId);

    boolean existsByOffer_Id(Long offerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transfer t WHERE t.id = :id")
    Optional<Transfer> findByIdForUpdate(@Param("id") Long id);
}
