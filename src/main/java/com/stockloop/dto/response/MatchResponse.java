
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.MatchStatus;

public record MatchResponse(
    Long id,
    Long inventoryId,
    Long demandId,
    Long productId,
    String productName,
    String sellerShop,
    String buyerShop,
    Integer availableSurplus,
    Integer requiredQuantity,
    Integer recommendedQuantity,
    BigDecimal sellerPrice,
    BigDecimal buyerMaxPrice,
    BigDecimal matchScore,
    String explanation,
    MatchStatus status,
    LocalDateTime createdAt
) {}
