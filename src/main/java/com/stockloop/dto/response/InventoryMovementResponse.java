package com.stockloop.dto.response;

import java.time.LocalDateTime;

public record InventoryMovementResponse(
    Long id,
    Long inventoryId,
    Long transferId,
    String movementType,
    Integer quantity,
    LocalDateTime createdAt
) {}