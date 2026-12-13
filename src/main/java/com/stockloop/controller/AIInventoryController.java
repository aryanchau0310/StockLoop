
package com.stockloop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Shop;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.service.AIInventoryAnalysisService;

@RestController
@RequestMapping("/api/ai")
public class AIInventoryController {

    private final AIInventoryAnalysisService analysisService;
    private final AppUserRepository appUserRepository;
    private final ShopRepository shopRepository;

    public AIInventoryController(
            AIInventoryAnalysisService analysisService,
            AppUserRepository appUserRepository,
            ShopRepository shopRepository) {

        this.analysisService = analysisService;
        this.appUserRepository = appUserRepository;
        this.shopRepository = shopRepository;
    }

    @PostMapping("/analyze-inventory/{inventoryId}")
    public ResponseEntity<AIRecommendationResponse> analyzeInventory(
            @PathVariable Long inventoryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        AppUser user = appUserRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Shop shop = shopRepository
                .findByOwner_Id(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shop not found"));

        AIRecommendationResponse response =
                analysisService.analyzeInventory(
                        inventoryId, shop.getId());

        return ResponseEntity.ok(response);
    }
}
