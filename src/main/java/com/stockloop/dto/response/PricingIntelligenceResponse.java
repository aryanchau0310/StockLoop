
package com.stockloop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PricingIntelligenceResponse(

        Long inventoryId,
        String productName,

        Integer availableQuantity,
        Integer surplusQuantity,

        BigDecimal purchasePrice,
        BigDecimal currentSellingPrice,
        BigDecimal minimumRecommendedPrice,
        BigDecimal suggestedSellingPrice,

        Double maximumDiscountPercentage,

        BigDecimal estimatedSurplusRevenue,
        BigDecimal estimatedSurplusCost,
        BigDecimal estimatedRecoveryProfit,

        String pricingStrategy,
        String pricingReason,

        LocalDate expiryDate,
        Long daysToExpiry

) {}
