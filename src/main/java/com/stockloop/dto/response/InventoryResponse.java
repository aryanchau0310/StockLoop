package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.stockloop.enums.ConditionStatus;

public record InventoryResponse(
    Long id,
    Long productId,
    String productName,
    String brand,
    String category,
    String unit,
    Integer quantity,
    Integer reservedQuantity,
    Integer availableQuantity,
    Integer surplusQuantity,
    BigDecimal purchasePrice,
    BigDecimal sellingPrice,
    LocalDate expiryDate,
    ConditionStatus conditionStatus,
    LocalDateTime updatedAt
) {}