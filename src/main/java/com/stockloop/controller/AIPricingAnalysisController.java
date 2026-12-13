
package com.stockloop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.service.AIPricingAnalysisService;

@RestController
@RequestMapping("/api/ai")
public class AIPricingAnalysisController {

    private final AIPricingAnalysisService pricingAnalysisService;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public AIPricingAnalysisController(
            AIPricingAnalysisService pricingAnalysisService,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {

        this.pricingAnalysisService = pricingAnalysisService;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    @PostMapping("/analyze-pricing/{inventoryId}")
    public ResponseEntity<AIRecommendationResponse> analyzePricing(
            @PathVariable Long inventoryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        AppUser user = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Long shopId = shopRepository
                .findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Shop not found"))
                .getId();

        AIRecommendationResponse response =
                pricingAnalysisService.analyzePricing(
                        inventoryId, shopId);

        return ResponseEntity.ok(response);
    }
}
