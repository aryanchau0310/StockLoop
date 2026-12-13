
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.TransferStatus;

public record TransferResponse(
        Long id,
        Long offerId,
        Long inventoryId,
        String productName,
        String sellerShop,
        String buyerShop,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalValue,
        TransferStatus status,
        boolean sellerConfirmed,
        boolean buyerConfirmed,
        LocalDateTime completedAt
) {
}
