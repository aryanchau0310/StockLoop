package com.stockloop.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.response.*;
import com.stockloop.entity.*;
import com.stockloop.enums.Role;
import com.stockloop.enums.TransferStatus;
import com.stockloop.repository.*;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;
    private final InventoryRepository inventoryRepository;
    private final TransferRepository transferRepository;
    private final ProductRepository productRepository;

    public AdminService(
            AppUserRepository userRepository,
            ShopRepository shopRepository,
            InventoryRepository inventoryRepository,
            TransferRepository transferRepository,
            ProductRepository productRepository) {

        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
        this.inventoryRepository = inventoryRepository;
        this.transferRepository = transferRepository;
        this.productRepository = productRepository;
    }

    public AdminOverviewResponse getOverview() {

        List<AppUser> users = userRepository.findAll();

        long sellers = users.stream()
                .filter(u -> u.getRole() == Role.SELLER)
                .count();

        long buyers = users.stream()
                .filter(u -> u.getRole() == Role.BUYER)
                .count();

        long completed = transferRepository.findAll().stream()
                .filter(t -> t.getStatus() == TransferStatus.COMPLETED)
                .count();

        long totalTransfers = transferRepository.count();

        return new AdminOverviewResponse(
                users.size(),
                sellers,
                buyers,
                shopRepository.count(),
                productRepository.count(),
                totalTransfers,
                completed,
                totalTransfers - completed
        );
    }

    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll().stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole().name(),
                        user.isActive(),
                        user.getCreatedAt()
                ))
                .toList();
    }

    public List<AdminShopResponse> getAllShops() {

        return shopRepository.findAll().stream()
                .map(shop -> new AdminShopResponse(
                        shop.getId(),
                        shop.getShopName(),
                        shop.getOwner().getName(),
                        shop.getOwner().getEmail(),
                        shop.getPhone(),
                        shop.getAddress(),
                        shop.getCity(),
                        shop.getCreatedAt()
                ))
                .toList();
    }

    public List<AdminInventoryResponse> getAllInventory() {

        return inventoryRepository.findAll().stream()
                .map(inventory -> new AdminInventoryResponse(
                        inventory.getId(),
                        inventory.getProduct().getProductName(),
                        inventory.getProduct().getBrand(),
                        inventory.getShop().getShopName(),
                        inventory.getQuantity(),
                        inventory.getReservedQuantity(),
                        inventory.getAvailableQuantity(),
                        inventory.getSurplusQuantity(),
                        inventory.getSellingPrice(),
                        inventory.getExpiryDate(),
                        inventory.getConditionStatus().name(),
                        inventory.getUpdatedAt()
                ))
                .toList();
    }

    public List<AdminTransferResponse> getAllTransfers() {

        return transferRepository.findAll().stream()
                .map(transfer -> new AdminTransferResponse(
                        transfer.getId(),
                        transfer.getSellerShop().getShopName(),
                        transfer.getBuyerShop().getShopName(),
                        transfer.getQuantity(),
                        transfer.getUnitPrice(),
                        transfer.getTotalValue(),
                        transfer.getStatus().name(),
                        transfer.isSellerConfirmed(),
                        transfer.isBuyerConfirmed(),
                        transfer.getCompletedAt()
                ))
                .toList();
    }
}