
package com.stockloop.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.PricingIntelligenceResponse;
import com.stockloop.entity.Inventory;
import com.stockloop.repository.InventoryRepository;

@Service
public class PricingIntelligenceService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal ONE_HUNDRED =
            new BigDecimal("100");

    private final InventoryRepository inventoryRepository;

    public PricingIntelligenceService(
            InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<PricingIntelligenceResponse> analyzeShopPricing(
            Long shopId) {

        return inventoryRepository.findByShop_Id(shopId)
                .stream()
                .map(this::analyzeInventory)
                .toList();
    }

    private PricingIntelligenceResponse analyzeInventory(
            Inventory inventory) {

        int available = Math.max(
                0,
                inventory.getAvailableQuantity() == null
                        ? 0 : inventory.getAvailableQuantity());

        int surplus = Math.max(
                0,
                inventory.getSurplusQuantity() == null
                        ? 0 : inventory.getSurplusQuantity());

        BigDecimal cost = inventory.getPurchasePrice() == null
                ? ZERO : inventory.getPurchasePrice();

        BigDecimal currentPrice =
                inventory.getSellingPrice() == null
                        ? ZERO : inventory.getSellingPrice();

        Long daysToExpiry = inventory.getExpiryDate() == null
                ? null
                : ChronoUnit.DAYS.between(
                        LocalDate.now(), inventory.getExpiryDate());

        BigDecimal minimumPrice =
                calculateMinimumPrice(cost);

        BigDecimal suggestedPrice =
                calculateSuggestedPrice(
                        cost, currentPrice, daysToExpiry, surplus);

        double discount = calculateDiscount(
                currentPrice, suggestedPrice);

        BigDecimal estimatedRevenue =
                suggestedPrice.multiply(BigDecimal.valueOf(surplus))
                        .setScale(2, RoundingMode.HALF_UP);

        BigDecimal estimatedCost =
                cost.multiply(BigDecimal.valueOf(surplus))
                        .setScale(2, RoundingMode.HALF_UP);

        BigDecimal recoveryProfit =
                estimatedRevenue.subtract(estimatedCost)
                        .setScale(2, RoundingMode.HALF_UP);

        String strategy = determineStrategy(
                daysToExpiry, surplus, suggestedPrice, cost);

        String reason = determineReason(
                strategy, daysToExpiry, surplus);

        return new PricingIntelligenceResponse(
                inventory.getId(),
                inventory.getProduct() == null
                        ? "Unknown Product"
                        : inventory.getProduct().getProductName(),
                available,
                surplus,
                cost,
                currentPrice,
                minimumPrice,
                suggestedPrice,
                discount,
                estimatedRevenue,
                estimatedCost,
                recoveryProfit,
                strategy,
                reason,
                inventory.getExpiryDate(),
                daysToExpiry
        );
    }

    private BigDecimal calculateMinimumPrice(BigDecimal cost) {

        // Minimum price protects the purchase cost.
        // This initial rule uses a 5% minimum margin.
        return cost.multiply(new BigDecimal("1.05"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSuggestedPrice(
            BigDecimal cost,
            BigDecimal currentPrice,
            Long daysToExpiry,
            int surplus) {

        if (surplus <= 0 || currentPrice.compareTo(ZERO) <= 0) {
            return currentPrice.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal discountFactor = new BigDecimal("1.00");

        if (daysToExpiry != null) {

            if (daysToExpiry < 0) {
                return ZERO.setScale(2, RoundingMode.HALF_UP);
            }

            if (daysToExpiry <= 3) {
                discountFactor = new BigDecimal("0.85");
            } else if (daysToExpiry <= 7) {
                discountFactor = new BigDecimal("0.90");
            } else if (daysToExpiry <= 15) {
                discountFactor = new BigDecimal("0.95");
            }
        }

        if (surplus >= 50) {
            discountFactor =
                    discountFactor.multiply(new BigDecimal("0.95"));
        }

        BigDecimal suggested = currentPrice.multiply(discountFactor);

        BigDecimal minimum = calculateMinimumPrice(cost);

        // Never recommend a price below the minimum.
        if (suggested.compareTo(minimum) < 0) {
            suggested = minimum;
        }

        return suggested.setScale(2, RoundingMode.HALF_UP);
    }

    private double calculateDiscount(
            BigDecimal currentPrice,
            BigDecimal suggestedPrice) {

        if (currentPrice.compareTo(ZERO) <= 0) {
            return 0;
        }

        BigDecimal discount = currentPrice.subtract(suggestedPrice)
                .multiply(ONE_HUNDRED)
                .divide(currentPrice, 2, RoundingMode.HALF_UP);

        return Math.max(0, discount.doubleValue());
    }

    private String determineStrategy(
            Long daysToExpiry,
            int surplus,
            BigDecimal suggestedPrice,
            BigDecimal cost) {

        if (daysToExpiry != null && daysToExpiry < 0) {
            return "HOLD";
        }

        if (surplus <= 0) {
            return "NORMAL";
        }

        if (daysToExpiry != null && daysToExpiry <= 3) {
            return "CLEARANCE";
        }

        if (daysToExpiry != null && daysToExpiry <= 7) {
            return "CLEARANCE";
        }

        if (suggestedPrice.compareTo(cost) <= 0) {
            return "HOLD";
        }

        if (surplus >= 50) {
            return "COMPETITIVE";
        }

        return "NORMAL";
    }

    private String determineReason(
            String strategy,
            Long daysToExpiry,
            int surplus) {

        return switch (strategy) {

            case "CLEARANCE" ->
                "Stock is approaching expiry. Consider a controlled "
                + "discount to recover value before spoilage.";

            case "COMPETITIVE" ->
                "Large surplus detected. A competitive price may "
                + "help attract nearby buyers.";

            case "HOLD" ->
                "Do not actively discount this stock. Check expiry "
                + "and pricing before offering it.";

            default ->
                "Current pricing appears suitable under the "
                + "initial pricing rules.";
        };
    }
}
