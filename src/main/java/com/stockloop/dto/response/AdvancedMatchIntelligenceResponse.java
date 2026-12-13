
package com.stockloop.dto.response;

public record AdvancedMatchIntelligenceResponse(

        Long matchId,
        Long inventoryId,
        Long demandId,
        Long productId,

        String productName,
        String sellerShop,
        String buyerShop,

        Integer availableSurplus,
        Integer requiredQuantity,
        Integer recommendedQuantity,

        Double quantityScore,
        Double priceScore,
        Double expiryUrgencyScore,
        Double demandUrgencyScore,
        Double distanceScore,

        Double intelligenceScore,
        String priority,
        String recommendation,
        String explanation

) {}
