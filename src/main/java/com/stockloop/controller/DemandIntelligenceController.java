
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stockloop.dto.response.DemandIntelligenceResponse;
import com.stockloop.service.DemandIntelligenceService;

@RestController
@RequestMapping("/api/intelligence/demand")
public class DemandIntelligenceController {

    private final DemandIntelligenceService demandService;

    public DemandIntelligenceController(
            DemandIntelligenceService demandService) {
        this.demandService = demandService;
    }

    @GetMapping
    public ResponseEntity<List<DemandIntelligenceResponse>>
            analyzeDemand() {

        return ResponseEntity.ok(
                demandService.analyzeMarketDemand());
    }
}
