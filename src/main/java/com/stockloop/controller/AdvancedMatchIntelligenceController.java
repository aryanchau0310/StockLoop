
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.stockloop.dto.response.AdvancedMatchIntelligenceResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Shop;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.service.AdvancedMatchIntelligenceService;

@RestController
@RequestMapping("/api/intelligence/matches")
public class AdvancedMatchIntelligenceController {

    private final AdvancedMatchIntelligenceService intelligenceService;
    private final AppUserRepository appUserRepository;
    private final ShopRepository shopRepository;

    public AdvancedMatchIntelligenceController(
            AdvancedMatchIntelligenceService intelligenceService,
            AppUserRepository appUserRepository,
            ShopRepository shopRepository) {

        this.intelligenceService = intelligenceService;
        this.appUserRepository = appUserRepository;
        this.shopRepository = shopRepository;
    }

    @GetMapping
    public ResponseEntity<List<AdvancedMatchIntelligenceResponse>>
            analyzeMatches(
                    @AuthenticationPrincipal UserDetails userDetails) {

        AppUser user = appUserRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Shop shop = shopRepository
                .findByOwner_Id(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shop not found"));

        return ResponseEntity.ok(
                intelligenceService.analyzeShopMatches(shop.getId()));
    }
}
