package com.stockloop.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.request.InventoryRequest;
import com.stockloop.dto.response.InventoryResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Inventory;
import com.stockloop.entity.Product;
import com.stockloop.entity.Shop;
import com.stockloop.enums.ConditionStatus;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.InventoryRepository;
import com.stockloop.repository.ProductRepository;
import com.stockloop.repository.ShopRepository;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final AppUserRepository userRepository;

    public InventoryService(InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            ShopRepository shopRepository,
            AppUserRepository userRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.shopRepository = shopRepository;
        this.userRepository = userRepository;
    }

    private AppUser getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));
    }

    private Shop getSellerShop(AppUser user) {
        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only sellers can manage inventory");
        }

        return shopRepository.findByOwner_Id(user.getId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Seller shop not found"));
    }

    private void validateSurplus(InventoryRequest request, int reserved) {

        int available = request.quantity() - reserved;

        if (request.surplusQuantity() > available) {
            throw new BadRequestException(
                    "Surplus cannot exceed available stock");
        }

        if (request.surplusQuantity() > 0
                && request.conditionStatus() != ConditionStatus.GOOD) {
            throw new BadRequestException(
                    "Only good-condition stock can be offered as surplus");
        }

        if (request.surplusQuantity() > 0
                && request.expiryDate() != null
                && !request.expiryDate().isAfter(LocalDate.now())) {
            throw new BadRequestException(
                    "Expired stock cannot be offered as surplus");
        }
    }

    @Transactional
    public InventoryResponse addInventory(InventoryRequest request) {

        AppUser user = getCurrentUser();
        Shop shop = getSellerShop(user);

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Product not found"));

        validateSurplus(request, 0);

        Inventory inventory = new Inventory();
        inventory.setShop(shop);
        inventory.setProduct(product);
        inventory.setQuantity(request.quantity());
        inventory.setReservedQuantity(0);
        inventory.setSurplusQuantity(request.surplusQuantity());
        inventory.setPurchasePrice(request.purchasePrice());
        inventory.setSellingPrice(request.sellingPrice());
        inventory.setExpiryDate(request.expiryDate());
        inventory.setConditionStatus(request.conditionStatus());
        inventory.setUpdatedAt(LocalDateTime.now());

        Inventory saved = inventoryRepository.save(inventory);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getMyInventory() {

        AppUser user = getCurrentUser();
        Shop shop = getSellerShop(user);

        return inventoryRepository
                .findByShop_IdOrderByUpdatedAtDesc(shop.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {

        AppUser user = getCurrentUser();
        Shop shop = getSellerShop(user);

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Inventory not found"));

        if (!inventory.getShop().getId().equals(shop.getId())) {
            throw new BadRequestException(
                    "You cannot access another shop's inventory");
        }

        return toResponse(inventory);
    }

    @Transactional
    public InventoryResponse updateInventory(Long id,
            InventoryRequest request) {

        AppUser user = getCurrentUser();
        Shop shop = getSellerShop(user);

        Inventory inventory = inventoryRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Inventory not found"));

        if (!inventory.getShop().getId().equals(shop.getId())) {
            throw new BadRequestException(
                    "You cannot update another shop's inventory");
        }

        if (request.quantity() < inventory.getReservedQuantity()) {
            throw new BadRequestException(
                    "Quantity cannot be less than reserved stock");
        }

        validateSurplus(request, inventory.getReservedQuantity());

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Product not found"));

        inventory.setProduct(product);
        inventory.setQuantity(request.quantity());
        inventory.setSurplusQuantity(request.surplusQuantity());
        inventory.setPurchasePrice(request.purchasePrice());
        inventory.setSellingPrice(request.sellingPrice());
        inventory.setExpiryDate(request.expiryDate());
        inventory.setConditionStatus(request.conditionStatus());
        inventory.setUpdatedAt(LocalDateTime.now());

        Inventory saved = inventoryRepository.save(inventory);

        return toResponse(saved);
    }

    private InventoryResponse toResponse(Inventory inventory) {

        Product product = inventory.getProduct();

        return new InventoryResponse(
                inventory.getId(),
                product.getId(),
                product.getProductName(),
                product.getBrand(),
                product.getCategory(),
                product.getUnit(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getSurplusQuantity(),
                inventory.getPurchasePrice(),
                inventory.getSellingPrice(),
                inventory.getExpiryDate(),
                inventory.getConditionStatus(),
                inventory.getUpdatedAt()
        );
    }
}