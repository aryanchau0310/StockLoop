
package com.stockloop.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.DemandIntelligenceResponse;
import com.stockloop.entity.DemandRecord;
import com.stockloop.entity.Inventory;
import com.stockloop.enums.ConditionStatus;
import com.stockloop.enums.DemandStatus;
import com.stockloop.repository.DemandRecordRepository;
import com.stockloop.repository.InventoryRepository;

@Service
public class DemandIntelligenceService {

    private final DemandRecordRepository demandRepository;
    private final InventoryRepository inventoryRepository;

    public DemandIntelligenceService(
            DemandRecordRepository demandRepository,
            InventoryRepository inventoryRepository) {

        this.demandRepository = demandRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<DemandIntelligenceResponse> analyzeMarketDemand() {

        List<DemandRecord> activeDemands =
                demandRepository.findByStatus(DemandStatus.ACTIVE);

        Map<Long, List<DemandRecord>> demandsByProduct =
                new LinkedHashMap<>();

        for (DemandRecord demand : activeDemands) {

            if (demand.getProduct() == null) {
                continue;
            }

            Long productId = demand.getProduct().getId();

            demandsByProduct
                    .computeIfAbsent(productId, key -> new ArrayList<>())
                    .add(demand);
        }

        List<DemandIntelligenceResponse> results =
                new ArrayList<>();

        for (Map.Entry<Long, List<DemandRecord>> entry
                : demandsByProduct.entrySet()) {

            results.add(analyzeProduct(
                    entry.getKey(), entry.getValue()));
        }

        return results.stream()
                .sorted(
                        Comparator.comparingInt(
                                (DemandIntelligenceResponse r) ->
                                        priorityRank(r.demandPriority()))
                                .thenComparing(
                                        DemandIntelligenceResponse
                                                ::unfulfilledDemandQuantity,
                                        Comparator.reverseOrder()))
                .toList();
    }

    private DemandIntelligenceResponse analyzeProduct(
            Long productId,
            List<DemandRecord> demands) {

        long totalDemand = 0;

        Set<Long> demandShopIds = new HashSet<>();

        for (DemandRecord demand : demands) {

            int required = demand.getRequiredQuantity() == null
                    ? 0 : demand.getRequiredQuantity();

            totalDemand += Math.max(0, required);

            if (demand.getShop() != null) {
                demandShopIds.add(demand.getShop().getId());
            }
        }

        List<Inventory> inventories =
                inventoryRepository.findByProduct_Id(productId);

        long availableSurplus = 0;

        Set<Long> supplyShopIds = new HashSet<>();

        for (Inventory inventory : inventories) {

            if (inventory.getShop() == null
                    || inventory.getConditionStatus()
                            != ConditionStatus.GOOD) {
                continue;
            }

            LocalDate expiryDate = inventory.getExpiryDate();

            if (expiryDate != null
                    && expiryDate.isBefore(LocalDate.now())) {
                continue;
            }

            int surplus = inventory.getSurplusQuantity() == null
                    ? 0 : inventory.getSurplusQuantity();

            int available = inventory.getAvailableQuantity() == null
                    ? 0 : inventory.getAvailableQuantity();

            int eligibleQuantity = Math.min(
                    Math.max(0, surplus),
                    Math.max(0, available));

            if (eligibleQuantity > 0) {

                availableSurplus += eligibleQuantity;

                supplyShopIds.add(inventory.getShop().getId());
            }
        }

        long shortage = Math.max(
                0, totalDemand - availableSurplus);

        double coverage = totalDemand <= 0
                ? 100.0
                : Math.min(
                        100.0,
                        availableSurplus * 100.0 / totalDemand);

        coverage = Math.round(coverage * 100.0) / 100.0;

        String priority = determinePriority(
                totalDemand, coverage, shortage);

        String marketStatus = determineMarketStatus(
                totalDemand, availableSurplus);

        String action = determineAction(
                totalDemand, availableSurplus, shortage, coverage);

        String productName = demands.get(0).getProduct()
                .getProductName();

        return new DemandIntelligenceResponse(
                productId,
                productName,
                totalDemand,
                availableSurplus,
                shortage,
                coverage,
                demandShopIds.size(),
                supplyShopIds.size(),
                priority,
                marketStatus,
                action
        );
    }

    private String determinePriority(
            long demand,
            double coverage,
            long shortage) {

        if (demand <= 0 || shortage <= 0) {
            return "LOW";
        }

        if (coverage < 25) {
            return "CRITICAL";
        }

        if (coverage < 50) {
            return "HIGH";
        }

        if (coverage < 80) {
            return "MEDIUM";
        }

        return "LOW";
    }

    private String determineMarketStatus(
            long demand,
            long supply) {

        if (demand <= 0) {
            return "NO_DEMAND";
        }

        if (supply == 0) {
            return "SUPPLY_SHORTAGE";
        }

        if (supply < demand) {
            return "PARTIAL_SUPPLY";
        }

        if (supply == demand) {
            return "BALANCED";
        }

        return "SURPLUS_AVAILABLE";
    }

    private String determineAction(
            long demand,
            long supply,
            long shortage,
            double coverage) {

        if (demand <= 0) {
            return "Monitor product demand.";
        }

        if (supply == 0) {
            return "Find nearby sellers with available surplus stock.";
        }

        if (shortage > 0) {
            return "Prioritize matching available surplus with active "
                    + "buyer demand. Remaining demand: " + shortage
                    + " units.";
        }

        if (supply > demand) {
            return "Sufficient supply detected. Identify additional "
                    + "buyers for remaining surplus stock.";
        }

        return "Supply and demand are balanced. Generate rescue matches.";
    }

    private int priorityRank(String priority) {

        return switch (priority) {
            case "CRITICAL" -> 1;
            case "HIGH" -> 2;
            case "MEDIUM" -> 3;
            default -> 4;
        };
    }
}
