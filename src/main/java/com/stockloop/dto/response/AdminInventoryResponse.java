package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminInventoryResponse(
    Long id,
    String productName,
    String brand,
    String shopName,
    Integer quantity,
    Integer reservedQuantity,
    Integer availableQuantity,
    Integer surplusQuantity,
    BigDecimal sellingPrice,
    LocalDate expiryDate,
    String conditionStatus,
    LocalDateTime updatedAt
) {}