package com.stockloop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockloop.entity.DemandRecord;
import com.stockloop.enums.DemandStatus;

public interface DemandRecordRepository
        extends JpaRepository<DemandRecord, Long> {

    List<DemandRecord> findByShop_Id(Long shopId);

    List<DemandRecord> findByStatus(DemandStatus status);

    List<DemandRecord> findByStatusAndProduct_Id(
            DemandStatus status, Long productId);

    Optional<DemandRecord> findByIdAndShop_Id(
            Long id, Long shopId);
}