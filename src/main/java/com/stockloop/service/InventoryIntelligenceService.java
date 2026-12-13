
package com.stockloop.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.InventoryIntelligenceResponse;
import com.stockloop.entity.Inventory;
import com.stockloop.repository.InventoryRepository;

@Service
public class InventoryIntelligenceService {

    private final InventoryRepository inventoryRepository;

    public InventoryIntelligenceService(
            InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<InventoryIntelligenceResponse> analyzeShopInventory(
            Long shopId) {

        List<Inventory> inventories =
                inventoryRepository.findByShop_Id(shopId);

        return inventories.stream()
                .map(this::analyzeInventory)
                .sorted(Comparator.comparing(
                        InventoryIntelligenceResponse::overallRiskScore)
                        .reversed())
                .toList();
    }

    private InventoryIntelligenceResponse analyzeInventory(
            Inventory inventory) {

        LocalDate today = LocalDate.now();

        Integer quantity = safe(inventory.getQuantity());
        Integer available = Math.max(
                0, safe(inventory.getAvailableQuantity()));
        Integer surplus = Math.max(
                0, safe(inventory.getSurplusQuantity()));

        LocalDate expiryDate = inventory.getExpiryDate();

        Long daysToExpiry = expiryDate == null
                ? null
                : ChronoUnit.DAYS.between(today, expiryDate);

        double expiryScore = calculateExpiryRisk(
                inventory, daysToExpiry);

        double surplusScore = calculateSurplusRisk(
                quantity, surplus);

        double overallScore =
                (expiryScore * 0.65)
                + (surplusScore * 0.35);

        overallScore = round(overallScore);

        String riskLevel = determineRiskLevel(overallScore);

        String primaryRisk = determinePrimaryRisk(
                expiryScore, surplusScore);

        BigDecimal unitPrice = inventory.getSellingPrice() == null
                ? BigDecimal.ZERO
                : inventory.getSellingPrice();

        BigDecimal surplusValue = unitPrice.multiply(
                BigDecimal.valueOf(surplus));

        List<String> recommendations = generateRecommendations(
                inventory,
                daysToExpiry,
                expiryScore,
                surplusScore,
                surplus,
                surplusValue
        );

        String productName = inventory.getProduct() == null
                ? "Unknown Product"
                : inventory.getProduct().getProductName();

        return new InventoryIntelligenceResponse(
                inventory.getId(),
                productName,
                quantity,
                available,
                surplus,
                expiryDate,
                daysToExpiry,
                round(expiryScore),
                round(surplusScore),
                overallScore,
                riskLevel,
                primaryRisk,
                surplusValue,
                recommendations
        );
    }

    private double calculateExpiryRisk(
            Inventory inventory,
            Long daysToExpiry) {

        if (inventory.getConditionStatus() != null
                && inventory.getConditionStatus().name()
                        .equals("EXPIRED")) {
            return 100;
        }

        if (daysToExpiry == null) {
            return 10;
        }

        if (daysToExpiry < 0) {
            return 100;
        }

        if (daysToExpiry <= 3) {
            return 90;
        }

        if (daysToExpiry <= 7) {
            return 75;
        }

        if (daysToExpiry <= 15) {
            return 50;
        }

        if (daysToExpiry <= 30) {
            return 30;
        }

        return 10;
    }

    private double calculateSurplusRisk(
            int totalQuantity,
            int surplusQuantity) {

        if (totalQuantity <= 0 || surplusQuantity <= 0) {
            return 0;
        }

        double surplusPercentage =
                (surplusQuantity * 100.0) / totalQuantity;

        if (surplusPercentage >= 60) {
            return 100;
        }

        if (surplusPercentage >= 40) {
            return 80;
        }

        if (surplusPercentage >= 20) {
            return 60;
        }

        if (surplusPercentage > 0) {
            return 35;
        }

        return 0;
    }

    private String determineRiskLevel(double score) {

        if (score >= 80) {
            return "CRITICAL";
        }

        if (score >= 60) {
            return "HIGH";
        }

        if (score >= 35) {
            return "MEDIUM";
        }

        return "LOW";
    }

    private String determinePrimaryRisk(
            double expiryScore,
            double surplusScore) {

        if (expiryScore > surplusScore) {
            return "EXPIRY_RISK";
        }

        if (surplusScore > expiryScore) {
            return "SURPLUS_RISK";
        }

        return "COMBINED_RISK";
    }

    private List<String> generateRecommendations(
            Inventory inventory,
            Long daysToExpiry,
            double expiryScore,
            double surplusScore,
            int surplus,
            BigDecimal surplusValue) {

        List<String> recommendations = new ArrayList<>();

        if (inventory.getConditionStatus() != null
                && inventory.getConditionStatus().name()
                        .equals("DAMAGED")) {
            recommendations.add(
                    "Inspect damaged stock and prevent it from "
                    + "being offered as good-condition inventory.");
        }

        if (expiryScore >= 90) {
            recommendations.add(
                    "Take immediate action on near-expiry or expired stock.");
        } else if (expiryScore >= 50) {
            recommendations.add(
                    "Prioritize selling or rescuing stock before its expiry date.");
        }

        if (surplusScore >= 80) {
            recommendations.add(
                    "High surplus detected. Generate rescue matches "
                    + "with nearby buyers.");
        } else if (surplusScore >= 60) {
            recommendations.add(
                    "Consider offering surplus stock to shops with active demand.");
        }

        if (surplus > 0) {
            recommendations.add(
                    "Estimated surplus stock value: "
                    + surplusValue.toPlainString());
        }

        if (daysToExpiry == null) {
            recommendations.add(
                    "Add an expiry date if this product has a shelf-life limit.");
        }

        if (recommendations.isEmpty()) {
            recommendations.add(
                    "Inventory appears stable. Continue monitoring "
                    + "stock levels and demand.");
        }

        return recommendations;
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
