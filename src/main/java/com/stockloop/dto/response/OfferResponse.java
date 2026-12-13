
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.OfferStatus;

public record OfferResponse(
    Long id,
    Long matchId,
    Long inventoryId,
    Long demandId,
    String productName,
    String sellerShop,
    String buyerShop,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice,
    OfferStatus status,
    String createdBy,
    LocalDateTime createdAt
) {}
