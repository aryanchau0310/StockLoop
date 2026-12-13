
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.DemandStatus;

public record DemandResponse(
    Long id,
    Long productId,
    String productName,
    String brand,
    Integer requiredQuantity,
    BigDecimal maxPrice,
    DemandStatus status,
    LocalDateTime createdAt
) {}
