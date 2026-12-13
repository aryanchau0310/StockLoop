package com.stockloop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stockloop.dto.response.*;
import com.stockloop.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewResponse> getOverview() {
        return ResponseEntity.ok(adminService.getOverview());
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/shops")
    public ResponseEntity<List<AdminShopResponse>> getShops() {
        return ResponseEntity.ok(adminService.getAllShops());
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<AdminInventoryResponse>> getInventory() {
        return ResponseEntity.ok(adminService.getAllInventory());
    }

    @GetMapping("/transfers")
    public ResponseEntity<List<AdminTransferResponse>> getTransfers() {
        return ResponseEntity.ok(adminService.getAllTransfers());
    }
}