
package com.stockloop.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.dto.response.InventoryIntelligenceResponse;
import com.stockloop.entity.AIRecommendation;
import com.stockloop.entity.Inventory;
import com.stockloop.repository.AIRecommendationRepository;
import com.stockloop.repository.InventoryRepository;

@Service
public class AIInventoryAnalysisService {

    private static final String RECOMMENDATION_TYPE =
            "INVENTORY_RISK_ANALYSIS";

    private final InventoryRepository inventoryRepository;
    private final AIRecommendationRepository recommendationRepository;
    private final InventoryIntelligenceService inventoryIntelligenceService;
    private final AdaptionAiService adaptionAiService;

    public AIInventoryAnalysisService(
            InventoryRepository inventoryRepository,
            AIRecommendationRepository recommendationRepository,
            InventoryIntelligenceService inventoryIntelligenceService,
            AdaptionAiService adaptionAiService) {

        this.inventoryRepository = inventoryRepository;
        this.recommendationRepository = recommendationRepository;
        this.inventoryIntelligenceService = inventoryIntelligenceService;
        this.adaptionAiService = adaptionAiService;
    }

    @Transactional
    public AIRecommendationResponse analyzeInventory(
            Long inventoryId, Long shopId) {

        Inventory inventory = inventoryRepository
                .findByIdAndShop_Id(inventoryId, shopId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found in your shop"));

        // Reuse the latest analysis if it is less than 24 hours old.
        List<AIRecommendation> previous =
                recommendationRepository
                        .findByInventory_IdOrderByCreatedAtDesc(
                                inventoryId);

        if (!previous.isEmpty()) {

            AIRecommendation latest = previous.get(0);

            if (RECOMMENDATION_TYPE.equals(
                        latest.getRecommendationType())
                    && latest.getCreatedAt() != null
                    && latest.getCreatedAt().isAfter(
                            LocalDateTime.now().minusHours(24))) {

                return toResponse(latest);
            }
        }

        List<InventoryIntelligenceResponse> analyses =
                inventoryIntelligenceService
                        .analyzeShopInventory(shopId);

        InventoryIntelligenceResponse javaAnalysis =
                analyses.stream()
                        .filter(item -> item.inventoryId()
                                .equals(inventoryId))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Java inventory analysis unavailable"));

        String instructions = """
                You are StockLoop AI, an expert inventory rescue
                business analyst for local grocery shops in India.

                Analyze only the Java-calculated inventory facts
                provided to you.

                Explain:
                1. The main inventory risk.
                2. Why this stock needs attention.
                3. Practical actions the shop owner can take.
                4. How the shop can reduce potential stock wastage.

                Rules:
                - Never invent sales history, demand, market prices,
                  or customer information.
                - Do not change inventory quantities.
                - Do not claim a transfer or sale has happened.
                - Do not recommend selling expired or damaged products.
                - Clearly distinguish facts from suggestions.
                - Use simple, professional English.
                - Return a concise business analysis with headings.
                - Return only the final answer, not internal reasoning.
                """;

        String input = """
                Analyze this inventory using the following
                verified Java calculations:

                Product: %s
                Total quantity: %d
                Available quantity: %d
                Surplus quantity: %d
                Expiry date: %s
                Days to expiry: %s
                Expiry risk score: %.2f/100
                Surplus risk score: %.2f/100
                Overall risk score: %.2f/100
                Java risk level: %s
                Primary risk: %s
                Estimated surplus value: %s

                Java recommendations:
                %s
                """.formatted(
                javaAnalysis.productName(),
                javaAnalysis.totalQuantity(),
                javaAnalysis.availableQuantity(),
                javaAnalysis.surplusQuantity(),
                javaAnalysis.expiryDate(),
                javaAnalysis.daysToExpiry(),
                javaAnalysis.expiryRiskScore(),
                javaAnalysis.surplusRiskScore(),
                javaAnalysis.overallRiskScore(),
                javaAnalysis.riskLevel(),
                javaAnalysis.primaryRisk(),
                javaAnalysis.estimatedSurplusValue(),
                javaAnalysis.recommendations()
        );

        String aiText = adaptionAiService.generateResponse(
                instructions, input);

        if (aiText == null || aiText.isBlank()) {
            throw new IllegalStateException(
                    "Adaption AI returned an empty recommendation");
        }

        AIRecommendation recommendation = new AIRecommendation();

        recommendation.setInventory(inventory);
        recommendation.setRecommendationType(
                RECOMMENDATION_TYPE);
        recommendation.setRecommendationText(aiText);
        recommendation.setConfidence(null);
        recommendation.setModelName(
                adaptionAiService.getModelName());

        AIRecommendation saved =
                recommendationRepository.save(recommendation);

        return toResponse(saved);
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
