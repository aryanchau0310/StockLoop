
package com.stockloop.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.dto.response.PricingIntelligenceResponse;
import com.stockloop.entity.AIRecommendation;
import com.stockloop.repository.AIRecommendationRepository;
import com.stockloop.repository.InventoryRepository;

@Service
public class AIPricingAnalysisService {

    private final InventoryRepository inventoryRepository;
    private final AIRecommendationRepository recommendationRepository;
    private final PricingIntelligenceService pricingIntelligenceService;
    private final AdaptionAiService adaptionAiService;

    public AIPricingAnalysisService(
            InventoryRepository inventoryRepository,
            AIRecommendationRepository recommendationRepository,
            PricingIntelligenceService pricingIntelligenceService,
            AdaptionAiService adaptionAiService) {

        this.inventoryRepository = inventoryRepository;
        this.recommendationRepository = recommendationRepository;
        this.pricingIntelligenceService = pricingIntelligenceService;
        this.adaptionAiService = adaptionAiService;
    }

    public AIRecommendationResponse analyzePricing(
            Long inventoryId, Long shopId) {

        // Verify inventory ownership.
        inventoryRepository.findByIdAndShop_Id(inventoryId, shopId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found or access denied"));

        // Reuse recommendation for 24 hours.
        List<AIRecommendation> previous =
                recommendationRepository
                        .findByInventory_IdOrderByCreatedAtDesc(inventoryId);

        if (!previous.isEmpty()) {

            AIRecommendation latest = previous.get(0);

            if ("SMART_PRICING_ADVICE".equals(
                    latest.getRecommendationType())
                    && latest.getCreatedAt() != null
                    && latest.getCreatedAt().isAfter(
                            LocalDateTime.now().minusHours(24))) {

                return toResponse(latest);
            }
        }

        // Get verified Java pricing calculations.
        PricingIntelligenceResponse pricing =
                pricingIntelligenceService
                        .analyzeShopPricing(shopId)
                        .stream()
                        .filter(item ->
                                item.inventoryId().equals(inventoryId))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Pricing analysis not available"));

        String instructions = """
                You are StockLoop AI, a pricing advisor for grocery shops.

                Explain the supplied Java pricing calculations.
                Give a practical recommendation in simple English.

                Rules:
                - Use only supplied facts.
                - Never invent market prices or demand.
                - Never recommend below the minimum price.
                - Explain the strategy and suggested price.
                - Explain expiry urgency and discount where relevant.
                - If strategy is HOLD, clearly warn the seller.
                - Never claim a sale or transfer has happened.
                - Keep the answer under 120 words.
                - Return only the final answer. Do not reveal reasoning.
                """;

        String input = """
                Product: %s
                Available stock: %s
                Surplus: %s
                Purchase price: %s
                Current selling price: %s
                Minimum safe price: %s
                Suggested price: %s
                Maximum discount: %s
                Estimated revenue: %s
                Estimated cost: %s
                Estimated profit: %s
                Strategy: %s
                Reason: %s
                Expiry date: %s
                Days until expiry: %s

                Give the seller your pricing recommendation.
                """.formatted(
                pricing.productName(),
                pricing.availableQuantity(),
                pricing.surplusQuantity(),
                pricing.purchasePrice(),
                pricing.currentSellingPrice(),
                pricing.minimumRecommendedPrice(),
                pricing.suggestedSellingPrice(),
                pricing.maximumDiscountPercentage(),
                pricing.estimatedSurplusRevenue(),
                pricing.estimatedSurplusCost(),
                pricing.estimatedRecoveryProfit(),
                pricing.pricingStrategy(),
                pricing.pricingReason(),
                pricing.expiryDate(),
                pricing.daysToExpiry()
        );

        String aiResponse =
                adaptionAiService.generateResponse(instructions, input);

        if (aiResponse == null || aiResponse.isBlank()) {
            throw new IllegalStateException(
                    "Adaption AI returned an empty pricing recommendation");
        }

        // Save AI recommendation.
        AIRecommendation recommendation = new AIRecommendation();

        recommendation.setInventory(
                inventoryRepository.findByIdAndShop_Id(inventoryId, shopId)
                        .orElseThrow());

        recommendation.setRecommendationType("SMART_PRICING_ADVICE");
        recommendation.setRecommendationText(aiResponse);
        recommendation.setConfidence(null);
        recommendation.setModelName(adaptionAiService.getModelName());

        recommendation =
                recommendationRepository.save(recommendation);

        return toResponse(recommendation);
    }

    private AIRecommendationResponse toResponse(
            AIRecommendation recommendation) {

        return new AIRecommendationResponse(
                recommendation.getId(),
                recommendation.getInventory().getId(),
                recommendation.getRecommendationType(),
                recommendation.getRecommendationText(),
                recommendation.getConfidence(),
                recommendation.getModelName(),
                recommendation.getCreatedAt()
        );
    }
}
