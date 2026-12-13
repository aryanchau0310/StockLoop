
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.stockloop.dto.request.CounterOfferRequest;
import com.stockloop.dto.request.OfferRequest;
import com.stockloop.dto.response.OfferResponse;
import com.stockloop.service.OfferService;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    public ResponseEntity<OfferResponse> createOffer(
            @Valid @RequestBody OfferRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(offerService.createOffer(request));
    }

    @GetMapping("/sent")
    public ResponseEntity<List<OfferResponse>> getSentOffers() {
        return ResponseEntity.ok(offerService.getSentOffers());
    }

    @GetMapping("/received")
    public ResponseEntity<List<OfferResponse>> getReceivedOffers() {
        return ResponseEntity.ok(offerService.getReceivedOffers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferResponse> getOfferById(
            @PathVariable Long id) {

        return ResponseEntity.ok(offerService.getOfferById(id));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<OfferResponse> acceptOffer(
            @PathVariable Long id) {

        return ResponseEntity.ok(offerService.acceptOffer(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<OfferResponse> rejectOffer(
            @PathVariable Long id) {

        return ResponseEntity.ok(offerService.rejectOffer(id));
    }

    @PostMapping("/{id}/counter")
    public ResponseEntity<OfferResponse> counterOffer(
            @PathVariable Long id,
            @Valid @RequestBody CounterOfferRequest request) {

        return ResponseEntity.ok(
                offerService.counterOffer(id, request));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OfferResponse> cancelOffer(
            @PathVariable Long id) {

        return ResponseEntity.ok(offerService.cancelOffer(id));
    }
}
