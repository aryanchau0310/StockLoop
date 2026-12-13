
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.stockloop.dto.response.TransferResponse;
import com.stockloop.service.TransferService;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/from-offer/{offerId}")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse createTransfer(@PathVariable Long offerId) {
        return transferService.createTransfer(offerId);
    }

    @PostMapping("/{id}/seller-confirm")
    public TransferResponse sellerConfirm(@PathVariable Long id) {
        return transferService.sellerConfirm(id);
    }

    @PostMapping("/{id}/buyer-confirm")
    public TransferResponse buyerConfirm(@PathVariable Long id) {
        return transferService.buyerConfirm(id);
    }

    @PostMapping("/{id}/cancel")
    public TransferResponse cancelTransfer(@PathVariable Long id) {
        return transferService.cancelTransfer(id);
    }

    @GetMapping("/{id}")
    public TransferResponse getTransfer(@PathVariable Long id) {
        return transferService.getTransfer(id);
    }

    @GetMapping
    public List<TransferResponse> getMyTransfers() {
        return transferService.getMyTransfers();
    }
}
