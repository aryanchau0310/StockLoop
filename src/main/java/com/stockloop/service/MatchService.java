
package com.stockloop.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.MatchResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.DemandRecord;
import com.stockloop.entity.Inventory;
import com.stockloop.entity.RescueMatch;
import com.stockloop.entity.Shop;
import com.stockloop.enums.ConditionStatus;
import com.stockloop.enums.DemandStatus;
import com.stockloop.enums.MatchStatus;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.DemandRecordRepository;
import com.stockloop.repository.InventoryRepository;
import com.stockloop.repository.RescueMatchRepository;
import com.stockloop.repository.ShopRepository;

@Service
public class MatchService {

    private final RescueMatchRepository matchRepository;
    private final InventoryRepository inventoryRepository;
    private final DemandRecordRepository demandRepository;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public MatchService(
            RescueMatchRepository matchRepository,
            InventoryRepository inventoryRepository,
            DemandRecordRepository demandRepository,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {

        this.matchRepository = matchRepository;
        this.inventoryRepository = inventoryRepository;
        this.demandRepository = demandRepository;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    private AppUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private Shop getCurrentShop(AppUser user) {

        return shopRepository.findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Shop not found"));
    }

    @Transactional
    public List<MatchResponse> generateMatches() {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can generate matches");
        }

        Shop buyerShop = getCurrentShop(user);

        List<DemandRecord> demands =
                demandRepository.findByShop_Id(buyerShop.getId());

        List<Inventory> inventories =
                inventoryRepository.findBySurplusQuantityGreaterThan(0);

        List<MatchResponse> generated = new ArrayList<>();

        for (DemandRecord demand : demands) {

            if (demand.getStatus() != DemandStatus.ACTIVE) {
                continue;
            }

            for (Inventory inventory : inventories) {

                if (!isEligible(inventory, demand)) {
                    continue;
                }

                if (matchRepository.existsByInventory_IdAndDemand_Id(
                        inventory.getId(), demand.getId())) {
                    continue;
                }

                int availableSurplus = Math.min(
                        inventory.getSurplusQuantity(),
                        inventory.getAvailableQuantity());

                int recommendedQuantity = Math.min(
                        availableSurplus,
                        demand.getRequiredQuantity());

                BigDecimal score = calculateScore(
                        inventory, demand, availableSurplus);

                String explanation = buildExplanation(
                        inventory, demand, recommendedQuantity, score);

                RescueMatch match = new RescueMatch();

                match.setInventory(inventory);
                match.setDemand(demand);
                match.setRecommendedQuantity(recommendedQuantity);
                match.setMatchScore(score);
                match.setExplanation(explanation);
                match.setStatus(MatchStatus.NEW);

                generated.add(toResponse(
                        matchRepository.save(match)));
            }
        }

        return generated;
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> getMyMatches() {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        List<RescueMatch> matches;

        if (user.getRole() == Role.BUYER) {
            matches = matchRepository.findByDemand_Shop_Id(shop.getId());
        } else if (user.getRole() == Role.SELLER) {
            matches = matchRepository.findByInventory_Shop_Id(shop.getId());
        } else {
            throw new BadRequestException(
                    "Use admin analytics to view all matches");
        }

        return matches.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchResponse getMatchById(Long id) {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        RescueMatch match = matchRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Match not found"));

        boolean isBuyer = match.getDemand().getShop().getId()
                .equals(shop.getId());

        boolean isSeller = match.getInventory().getShop().getId()
                .equals(shop.getId());

        if (!isBuyer && !isSeller) {
            throw new BadRequestException(
                    "You are not authorized to view this match");
        }

        return toResponse(match);
    }

    private boolean isEligible(
            Inventory inventory, DemandRecord demand) {

        if (!inventory.getProduct().getId()
                .equals(demand.getProduct().getId())) {
            return false;
        }

        if (inventory.getConditionStatus() != ConditionStatus.GOOD) {
            return false;
        }

        if (inventory.getExpiryDate() != null
                && inventory.getExpiryDate().isBefore(LocalDate.now())) {
            return false;
        }

        int availableSurplus = Math.min(
                inventory.getSurplusQuantity(),
                inventory.getAvailableQuantity());

        if (availableSurplus <= 0) {
            return false;
        }

        if (inventory.getSellingPrice() == null
                || demand.getMaxPrice() == null
                || inventory.getSellingPrice()
                        .compareTo(demand.getMaxPrice()) > 0) {
            return false;
        }

        return true;
    }

    private BigDecimal calculateScore(
            Inventory inventory,
            DemandRecord demand,
            int availableSurplus) {

        double distanceScore = calculateDistanceScore(
                inventory.getShop(), demand.getShop());

        double quantityScore = Math.min(
                100.0,
                (availableSurplus * 100.0)
                        / demand.getRequiredQuantity());

        double priceScore = demand.getMaxPrice()
                .subtract(inventory.getSellingPrice())
                .multiply(BigDecimal.valueOf(100))
                .divide(demand.getMaxPrice(), 2,
                        java.math.RoundingMode.HALF_UP)
                .doubleValue();

        priceScore = Math.max(0, Math.min(100, priceScore));

        double expiryScore = calculateExpiryScore(
                inventory.getExpiryDate());

        double total = (distanceScore * 0.30)
                + (quantityScore * 0.30)
                + (priceScore * 0.25)
                + (expiryScore * 0.15);

        return BigDecimal.valueOf(total)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private double calculateDistanceScore(Shop seller, Shop buyer) {

        if (seller.getLatitude() == null
                || seller.getLongitude() == null
                || buyer.getLatitude() == null
                || buyer.getLongitude() == null) {
            return 50.0;
        }

        double distance = haversine(
                seller.getLatitude(), seller.getLongitude(),
                buyer.getLatitude(), buyer.getLongitude());

        return Math.max(0, 100 - (distance / 50.0 * 100));
    }

    private double haversine(
            double lat1, double lon1,
            double lat2, double lon2) {

        double earthRadius = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return 2 * earthRadius
                * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private double calculateExpiryScore(LocalDate expiryDate) {

        if (expiryDate == null) {
            return 50.0;
        }

        long days = ChronoUnit.DAYS.between(
                LocalDate.now(), expiryDate);

        if (days <= 3) return 30;
        if (days <= 7) return 60;
        if (days <= 15) return 80;

        return 100;
    }

    private String buildExplanation(
            Inventory inventory,
            DemandRecord demand,
            int quantity,
            BigDecimal score) {

        return "Same product matched. Seller has "
                + quantity + " units available for the buyer's demand. "
                + "Seller price is within the buyer's maximum price. "
                + "Match score: " + score + "/100.";
    }

    private MatchResponse toResponse(RescueMatch match) {

        Inventory inventory = match.getInventory();
        DemandRecord demand = match.getDemand();

        int availableSurplus = Math.max(0, Math.min(
                inventory.getSurplusQuantity(),
                inventory.getAvailableQuantity()));

        return new MatchResponse(
                match.getId(),
                inventory.getId(),
                demand.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getProductName(),
                inventory.getShop().getShopName(),
                demand.getShop().getShopName(),
                availableSurplus,
                demand.getRequiredQuantity(),
                match.getRecommendedQuantity(),
                inventory.getSellingPrice(),
                demand.getMaxPrice(),
                match.getMatchScore(),
                match.getExplanation(),
                match.getStatus(),
                match.getCreatedAt()
        );
    }
}
