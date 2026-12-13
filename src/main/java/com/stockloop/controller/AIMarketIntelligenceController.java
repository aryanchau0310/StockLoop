
package com.stockloop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.stockloop.dto.response.AIInsightResponse;
import com.stockloop.dto.response.AIRecommendationResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.service.AIMarketIntelligenceService;

@RestController
@RequestMapping("/api/ai")
public class AIMarketIntelligenceController {

    private final AIMarketIntelligenceService intelligenceService;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public AIMarketIntelligenceController(
            AIMarketIntelligenceService intelligenceService,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {

        this.intelligenceService = intelligenceService;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    @PostMapping("/analyze-demand")
    public ResponseEntity<AIInsightResponse> analyzeDemand() {

        return ResponseEntity.ok(
                intelligenceService.analyzeDemand());
    }

    @PostMapping("/explain-match/{matchId}")
    public ResponseEntity<AIRecommendationResponse> explainMatch(
            @PathVariable Long matchId,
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

        return ResponseEntity.ok(
                intelligenceService.explainMatch(matchId, shopId));
    }
}
