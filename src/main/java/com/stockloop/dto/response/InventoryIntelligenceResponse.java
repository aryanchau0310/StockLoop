
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InventoryIntelligenceResponse(

        Long inventoryId,
        String productName,

        Integer totalQuantity,
        Integer availableQuantity,
        Integer surplusQuantity,

        LocalDate expiryDate,
        Long daysToExpiry,

        Double expiryRiskScore,
        Double surplusRiskScore,
        Double overallRiskScore,

        String riskLevel,
        String primaryRisk,

        BigDecimal estimatedSurplusValue,

        List<String> recommendations

) {}
