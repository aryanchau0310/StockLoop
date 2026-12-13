
package com.stockloop.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.AdvancedMatchIntelligenceResponse;
import com.stockloop.entity.DemandRecord;
import com.stockloop.entity.Inventory;
import com.stockloop.entity.RescueMatch;
import com.stockloop.entity.Shop;
import com.stockloop.enums.MatchStatus;
import com.stockloop.repository.RescueMatchRepository;

@Service
public class AdvancedMatchIntelligenceService {

    private final RescueMatchRepository matchRepository;

    public AdvancedMatchIntelligenceService(
            RescueMatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    @Transactional(readOnly = true)
    public List<AdvancedMatchIntelligenceResponse> analyzeShopMatches(
            Long shopId) {

        return matchRepository.findAll()
                .stream()
                .filter(match ->
                        match.getStatus() != MatchStatus.CLOSED)
                .filter(match ->
                        belongsToShop(match, shopId))
                .map(this::analyzeMatch)
                .sorted(
                        Comparator.comparing(
                                AdvancedMatchIntelligenceResponse
                                        ::intelligenceScore)
                                .reversed())
                .toList();
    }

    private boolean belongsToShop(
            RescueMatch match, Long shopId) {

        if (match.getInventory() == null
                || match.getDemand() == null) {
            return false;
        }

        Shop sellerShop = match.getInventory().getShop();
        Shop buyerShop = match.getDemand().getShop();

        return (sellerShop != null
                    && sellerShop.getId().equals(shopId))
                || (buyerShop != null
                    && buyerShop.getId().equals(shopId));
    }

    private AdvancedMatchIntelligenceResponse analyzeMatch(
            RescueMatch match) {

        Inventory inventory = match.getInventory();
        DemandRecord demand = match.getDemand();

        int available = Math.max(
                0, safe(inventory.getAvailableQuantity()));

        int required = Math.max(
                0, safe(demand.getRequiredQuantity()));

        int recommended = Math.max(
                0, safe(match.getRecommendedQuantity()));

        double quantityScore = calculateQuantityScore(
                recommended, required);

        double priceScore = calculatePriceScore(
                inventory.getSellingPrice(),
                demand.getMaxPrice());

        double expiryScore = calculateExpiryUrgency(
                inventory.getExpiryDate());

        double demandScore = calculateDemandUrgency(
                demand);

        double distanceScore = calculateDistanceScore(
                inventory.getShop(),
                demand.getShop());

        double totalScore =
                quantityScore * 0.25
                + priceScore * 0.20
                + expiryScore * 0.20
                + demandScore * 0.20
                + distanceScore * 0.15;

        totalScore = round(totalScore);

        String priority = determinePriority(totalScore);

        String recommendation = determineRecommendation(
                totalScore, expiryScore, demandScore);

        String explanation = buildExplanation(
                quantityScore,
                priceScore,
                expiryScore,
                demandScore,
                distanceScore,
                recommended,
                required
        );

        String productName = inventory.getProduct() == null
                ? "Unknown Product"
                : inventory.getProduct().getProductName();

        return new AdvancedMatchIntelligenceResponse(
                match.getId(),
                inventory.getId(),
                demand.getId(),
                inventory.getProduct() == null
                        ? null : inventory.getProduct().getId(),
                productName,
                inventory.getShop() == null
                        ? "Unknown Seller"
                        : inventory.getShop().getShopName(),
                demand.getShop() == null
                        ? "Unknown Buyer"
                        : demand.getShop().getShopName(),
                available,
                required,
                recommended,
                round(quantityScore),
                round(priceScore),
                round(expiryScore),
                round(demandScore),
                round(distanceScore),
                totalScore,
                priority,
                recommendation,
                explanation
        );
    }

    private double calculateQuantityScore(
            int recommended, int required) {

        if (required <= 0) {
            return 0;
        }

        return Math.min(
                100, recommended * 100.0 / required);
    }

    private double calculatePriceScore(
            BigDecimal sellerPrice,
            BigDecimal buyerMaxPrice) {

        if (sellerPrice == null || buyerMaxPrice == null
                || buyerMaxPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        if (sellerPrice.compareTo(buyerMaxPrice) > 0) {
            return 0;
        }

        double discount = buyerMaxPrice
                .subtract(sellerPrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(buyerMaxPrice, 4,
                        java.math.RoundingMode.HALF_UP)
                .doubleValue();

        return Math.min(100, 50 + discount * 2);
    }

    private double calculateExpiryUrgency(
            LocalDate expiryDate) {

        if (expiryDate == null) {
            return 30;
        }

        long days = ChronoUnit.DAYS.between(
                LocalDate.now(), expiryDate);

        if (days < 0) {
            return 0;
        }

        if (days <= 2) {
            return 100;
        }

        if (days <= 5) {
            return 90;
        }

        if (days <= 7) {
            return 75;
        }

        if (days <= 15) {
            return 55;
        }

        if (days <= 30) {
            return 35;
        }

        return 15;
    }

    private double calculateDemandUrgency(
            DemandRecord demand) {

        if (demand.getCreatedAt() == null) {
            return 30;
        }

        long age = ChronoUnit.DAYS.between(
                demand.getCreatedAt().toLocalDate(),
                LocalDate.now());

        if (age >= 14) {
            return 100;
        }

        if (age >= 7) {
            return 80;
        }

        if (age >= 3) {
            return 60;
        }

        if (age >= 1) {
            return 40;
        }

        return 20;
    }

    private double calculateDistanceScore(
            Shop seller, Shop buyer) {

        if (seller == null || buyer == null
                || seller.getLatitude() == null
                || seller.getLongitude() == null
                || buyer.getLatitude() == null
                || buyer.getLongitude() == null) {
            return 50;
        }

        double distance = haversineDistance(
                seller.getLatitude(),
                seller.getLongitude(),
                buyer.getLatitude(),
                buyer.getLongitude());

        if (distance <= 2) {
            return 100;
        }

        if (distance <= 5) {
            return 85;
        }

        if (distance <= 10) {
            return 65;
        }

        if (distance <= 20) {
            return 40;
        }

        if (distance <= 50) {
            return 20;
        }

        return 0;
    }

    private double haversineDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        final double earthRadius = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadius * c;
    }

    private String determinePriority(double score) {

        if (score >= 80) {
            return "CRITICAL";
        }

        if (score >= 65) {
            return "HIGH";
        }

        if (score >= 45) {
            return "MEDIUM";
        }

        return "LOW";
    }

    private String determineRecommendation(
            double score,
            double expiryScore,
            double demandScore) {

        if (score >= 80) {
            return "PRIORITIZE_RESCUE";
        }

        if (expiryScore >= 90) {
            return "URGENT_STOCK_CLEARANCE";
        }

        if (demandScore >= 80) {
            return "PRIORITIZE_BUYER_DEMAND";
        }

        if (score >= 45) {
            return "CONSIDER_MATCH";
        }

        return "LOW_PRIORITY";
    }

    private String buildExplanation(
            double quantity,
            double price,
            double expiry,
            double demand,
            double distance,
            int recommended,
            int required) {

        return "Recommended quantity: " + recommended
                + " out of " + required
                + ". Quantity score: " + round(quantity)
                + ", price score: " + round(price)
                + ", expiry urgency: " + round(expiry)
                + ", buyer demand urgency: " + round(demand)
                + ", distance score: " + round(distance)
                + ". Combined intelligence score: "
                + round(
                        quantity * 0.25
                        + price * 0.20
                        + expiry * 0.20
                        + demand * 0.20
                        + distance * 0.15)
                + "/100.";
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
