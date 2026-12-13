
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

import com.stockloop.dto.response.PricingIntelligenceResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Shop;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.service.PricingIntelligenceService;

@RestController
@RequestMapping("/api/intelligence/pricing")
public class PricingIntelligenceController {

    private final PricingIntelligenceService pricingService;
    private final AppUserRepository appUserRepository;
    private final ShopRepository shopRepository;

    public PricingIntelligenceController(
            PricingIntelligenceService pricingService,
            AppUserRepository appUserRepository,
            ShopRepository shopRepository) {

        this.pricingService = pricingService;
        this.appUserRepository = appUserRepository;
        this.shopRepository = shopRepository;
    }

    @GetMapping
    public ResponseEntity<List<PricingIntelligenceResponse>>
            analyzePricing(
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
                pricingService.analyzeShopPricing(shop.getId()));
    }
}
