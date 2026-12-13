package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminTransferResponse(
    Long id,
    String sellerShopName,
    String buyerShopName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalValue,
    String status,
    boolean sellerConfirmed,
    boolean buyerConfirmed,
    LocalDateTime completedAt
) {}