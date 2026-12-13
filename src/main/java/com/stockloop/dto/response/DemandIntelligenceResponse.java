
package com.stockloop.dto.response;

public record DemandIntelligenceResponse(

        Long productId,
        String productName,

        Long totalDemandQuantity,
        Long availableSurplusQuantity,
        Long unfulfilledDemandQuantity,

        Double supplyCoveragePercentage,

        Integer numberOfDemandShops,
        Integer numberOfSupplyShops,

        String demandPriority,
        String marketStatus,
        String recommendedAction

) {}
