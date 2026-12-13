
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.stockloop.dto.request.DemandRequest;
import com.stockloop.dto.response.DemandResponse;
import com.stockloop.service.DemandService;

@RestController
@RequestMapping("/api/demand")
public class DemandController {

    private final DemandService demandService;

    public DemandController(DemandService demandService) {
        this.demandService = demandService;
    }

    @PostMapping
    public ResponseEntity<DemandResponse> createDemand(
            @Valid @RequestBody DemandRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(demandService.createDemand(request));
    }

    @GetMapping
    public ResponseEntity<List<DemandResponse>> getMyDemands() {

        return ResponseEntity.ok(demandService.getMyDemands());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandResponse> getDemandById(
            @PathVariable Long id) {

        return ResponseEntity.ok(demandService.getDemandById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DemandResponse> updateDemand(
            @PathVariable Long id,
            @Valid @RequestBody DemandRequest request) {

        return ResponseEntity.ok(
                demandService.updateDemand(id, request));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<DemandResponse> cancelDemand(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                demandService.cancelDemand(id));
    }
}
