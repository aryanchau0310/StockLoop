
package com.stockloop.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.stockloop.dto.response.AIInsightResponse;
import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.dto.response.AdvancedMatchIntelligenceResponse;
import com.stockloop.dto.response.DemandIntelligenceResponse;
import com.stockloop.entity.AIRecommendation;
import com.stockloop.repository.AIRecommendationRepository;
import com.stockloop.repository.InventoryRepository;

@Service
public class AIMarketIntelligenceService {

    private final DemandIntelligenceService demandService;
    private final AdvancedMatchIntelligenceService matchService;
    private final AIRecommendationRepository recommendationRepository;
    private final InventoryRepository inventoryRepository;
    private final AdaptionAiService adaptionAiService;

    public AIMarketIntelligenceService(
            DemandIntelligenceService demandService,
            AdvancedMatchIntelligenceService matchService,
            AIRecommendationRepository recommendationRepository,
            InventoryRepository inventoryRepository,
            AdaptionAiService adaptionAiService) {

        this.demandService = demandService;
        this.matchService = matchService;
        this.recommendationRepository = recommendationRepository;
        this.inventoryRepository = inventoryRepository;
        this.adaptionAiService = adaptionAiService;
    }

    public AIInsightResponse analyzeDemand() {

        List<DemandIntelligenceResponse> data =
                demandService.analyzeMarketDemand();

        if (data.isEmpty()) {
            return new AIInsightResponse(
                    "AI_DEMAND_ANALYSIS", "Adaption AI",
                    adaptionAiService.getModelName(),
                    "No active market demand is currently available. "
                    + "Continue monitoring buyer requirements and surplus stock.",
                    LocalDateTime.now());
        }

        StringBuilder facts = new StringBuilder();

        for (int i = 0; i < Math.min(data.size(), 15); i++) {
            DemandIntelligenceResponse d = data.get(i);

            facts.append("""
                    Product: %s
                    Demand: %s
                    Available surplus: %s
                    Unfulfilled demand: %s
                    Coverage: %s%%
                    Demand shops: %s
                    Supply shops: %s
                    Priority: %s
                    Market status: %s
                    Java action: %s

                    """.formatted(
                    d.productName(), d.totalDemandQuantity(),
                    d.availableSurplusQuantity(),
                    d.unfulfilledDemandQuantity(),
                    d.supplyCoveragePercentage(),
                    d.numberOfDemandShops(), d.numberOfSupplyShops(),
                    d.demandPriority(), d.marketStatus(),
                    d.recommendedAction()));
        }

        String instructions = """
                You are StockLoop AI.
                Analyze the supplied grocery inventory demand data.
                Identify the biggest shortage and available supply opportunities.
                Give 3 short business recommendations.
                Use only supplied facts.
                Do not invent market data.
                Maximum 70 words.
                Return final answer only.
                """;

        String result = adaptionAiService.generateResponse(
                instructions, facts.toString());

        if (result == null || result.isBlank()) {
            throw new IllegalStateException(
                    "Adaption AI returned empty demand analysis");
        }

        return new AIInsightResponse(
                "AI_DEMAND_ANALYSIS", "Adaption AI",
                adaptionAiService.getModelName(),
                result, LocalDateTime.now());
    }

    public AIRecommendationResponse explainMatch(
            Long matchId, Long shopId) {

        AdvancedMatchIntelligenceResponse match =
                matchService.analyzeShopMatches(shopId).stream()
                        .filter(item ->
                                Objects.equals(item.matchId(), matchId))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Match not found or access denied"));

        String type = "MATCH_EXPLANATION_" + matchId;

        List<AIRecommendation> previous =
                recommendationRepository
                        .findByInventory_IdOrderByCreatedAtDesc(
                                match.inventoryId());

        for (AIRecommendation old : previous) {
            if (type.equals(old.getRecommendationType())
                    && old.getCreatedAt() != null
                    && old.getCreatedAt().isAfter(
                            LocalDateTime.now().minusHours(24))) {
                return toResponse(old);
            }
        }

        String instructions = """
                You are StockLoop AI.
                Explain this seller-buyer product match.
                Explain its score and main advantage.
                Give one practical recommendation.
                Use only supplied facts.
                Maximum 60 words.
                Return final answer only.
                """;

        String input = """
                Product: %s
                Seller: %s
                Buyer: %s
                Available surplus: %s
                Required quantity: %s
                Recommended quantity: %s
                Quantity score: %s
                Price score: %s
                Expiry urgency score: %s
                Demand urgency score: %s
                Distance score: %s
                Overall score: %s/100
                Priority: %s
                Java recommendation: %s
                Java explanation: %s
                """.formatted(
                match.productName(), match.sellerShop(),
                match.buyerShop(), match.availableSurplus(),
                match.requiredQuantity(), match.recommendedQuantity(),
                match.quantityScore(), match.priceScore(),
                match.expiryUrgencyScore(), match.demandUrgencyScore(),
                match.distanceScore(), match.intelligenceScore(),
                match.priority(), match.recommendation(),
                match.explanation());

        String result = adaptionAiService.generateResponse(
                instructions, input);

        if (result == null || result.isBlank()) {
            throw new IllegalStateException(
                    "Adaption AI returned empty match explanation");
        }

        AIRecommendation recommendation = new AIRecommendation();

        recommendation.setInventory(
                inventoryRepository.findById(match.inventoryId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Matched inventory not found")));

        recommendation.setRecommendationType(type);
        recommendation.setRecommendationText(result);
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
                recommendation.getCreatedAt());
    }
}
