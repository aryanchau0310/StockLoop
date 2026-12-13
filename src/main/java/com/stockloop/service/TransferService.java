
package com.stockloop.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.entity.AppUser;
import com.stockloop.entity.Inventory;
import com.stockloop.entity.InventoryMovement;
import com.stockloop.entity.Offer;
import com.stockloop.entity.Shop;
import com.stockloop.entity.Transfer;
import com.stockloop.dto.response.TransferResponse;
import com.stockloop.enums.MovementType;
import com.stockloop.enums.OfferStatus;
import com.stockloop.enums.Role;
import com.stockloop.enums.TransferStatus;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ConflictException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.InventoryMovementRepository;
import com.stockloop.repository.InventoryRepository;
import com.stockloop.repository.OfferRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.repository.TransferRepository;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final OfferRepository offerRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository movementRepository;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public TransferService(
            TransferRepository transferRepository,
            OfferRepository offerRepository,
            InventoryRepository inventoryRepository,
            InventoryMovementRepository movementRepository,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {

        this.transferRepository = transferRepository;
        this.offerRepository = offerRepository;
        this.inventoryRepository = inventoryRepository;
        this.movementRepository = movementRepository;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    private AppUser getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private Shop getCurrentShop(AppUser user) {
        return shopRepository.findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Shop not found"));
    }

    private void addMovement(
            Inventory inventory,
            Transfer transfer,
            MovementType type,
            Integer quantity) {

        InventoryMovement movement = new InventoryMovement();
        movement.setInventory(inventory);
        movement.setTransfer(transfer);
        movement.setMovementType(type);
        movement.setQuantity(quantity);

        movementRepository.save(movement);
    }

    private TransferResponse toResponse(Transfer transfer) {

        Inventory inventory = transfer.getOffer()
                .getMatch().getInventory();

        return new TransferResponse(
                transfer.getId(),
                transfer.getOffer().getId(),
                inventory.getId(),
                inventory.getProduct().getProductName(),
                transfer.getSellerShop().getShopName(),
                transfer.getBuyerShop().getShopName(),
                transfer.getQuantity(),
                transfer.getUnitPrice(),
                transfer.getTotalValue(),
                transfer.getStatus(),
                transfer.isSellerConfirmed(),
                transfer.isBuyerConfirmed(),
                transfer.getCompletedAt()
        );
    }

    @Transactional
    public TransferResponse createTransfer(Long offerId) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can create a transfer");
        }

        Shop buyerShop = getCurrentShop(user);

        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found"));

        if (!offer.getBuyerShop().getId().equals(buyerShop.getId())) {
            throw new BadRequestException(
                    "You cannot create a transfer for this offer");
        }

        if (offer.getStatus() != OfferStatus.ACCEPTED) {
            throw new BadRequestException(
                    "Only accepted offers can create transfers");
        }

        if (transferRepository.existsByOffer_Id(offerId)) {
            throw new ConflictException(
                    "A transfer already exists for this offer");
        }

        Inventory sourceInventory = inventoryRepository
                .findByIdForUpdate(
                        offer.getMatch().getInventory().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inventory not found"));

        int quantity = offer.getQuantity();

        if (sourceInventory.getAvailableQuantity() < quantity
                || sourceInventory.getSurplusQuantity() < quantity) {

            throw new ConflictException(
                    "Insufficient available surplus stock");
        }

        sourceInventory.setReservedQuantity(
                sourceInventory.getReservedQuantity() + quantity);

        sourceInventory.setUpdatedAt(LocalDateTime.now());

        inventoryRepository.save(sourceInventory);

        Transfer transfer = new Transfer();
        transfer.setOffer(offer);
        transfer.setSellerShop(offer.getSellerShop());
        transfer.setBuyerShop(offer.getBuyerShop());
        transfer.setQuantity(quantity);
        transfer.setUnitPrice(offer.getUnitPrice());
        transfer.setTotalValue(offer.getTotalPrice());
        transfer.setStatus(TransferStatus.AWAITING_CONFIRMATION);

        Transfer savedTransfer = transferRepository.save(transfer);

        addMovement(
                sourceInventory,
                savedTransfer,
                MovementType.RESERVE,
                quantity);

        return toResponse(savedTransfer);
    }

    @Transactional
    public TransferResponse sellerConfirm(Long transferId) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only sellers can confirm handover");
        }

        Shop sellerShop = getCurrentShop(user);

        Transfer transfer = transferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        if (!transfer.getSellerShop().getId().equals(sellerShop.getId())) {
            throw new BadRequestException(
                    "You cannot confirm this transfer");
        }

        if (transfer.getStatus() != TransferStatus.AWAITING_CONFIRMATION) {
            throw new ConflictException(
                    "Transfer is not awaiting confirmation");
        }

        if (transfer.isSellerConfirmed()) {
            throw new ConflictException(
                    "Seller has already confirmed this transfer");
        }

        transfer.setSellerConfirmed(true);

        completeIfBothConfirmed(transfer);

        return toResponse(transferRepository.save(transfer));
    }

    @Transactional
    public TransferResponse buyerConfirm(Long transferId) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can confirm receipt");
        }

        Shop buyerShop = getCurrentShop(user);

        Transfer transfer = transferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        if (!transfer.getBuyerShop().getId().equals(buyerShop.getId())) {
            throw new BadRequestException(
                    "You cannot confirm this transfer");
        }

        if (transfer.getStatus() != TransferStatus.AWAITING_CONFIRMATION) {
            throw new ConflictException(
                    "Transfer is not awaiting confirmation");
        }

        if (transfer.isBuyerConfirmed()) {
            throw new ConflictException(
                    "Buyer has already confirmed this transfer");
        }

        transfer.setBuyerConfirmed(true);

        completeIfBothConfirmed(transfer);

        return toResponse(transferRepository.save(transfer));
    }

    private void completeIfBothConfirmed(Transfer transfer) {

        if (!transfer.isSellerConfirmed()
                || !transfer.isBuyerConfirmed()) {
            return;
        }

        Inventory source = inventoryRepository.findByIdForUpdate(
                transfer.getOffer().getMatch().getInventory().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seller inventory not found"));

        int quantity = transfer.getQuantity();

        if (source.getReservedQuantity() < quantity
                || source.getQuantity() < quantity
                || source.getSurplusQuantity() < quantity) {

            throw new ConflictException(
                    "Reserved inventory is no longer available");
        }

        // Deduct stock from seller.
        source.setQuantity(source.getQuantity() - quantity);
        source.setReservedQuantity(
                source.getReservedQuantity() - quantity);
        source.setSurplusQuantity(
                source.getSurplusQuantity() - quantity);
        source.setUpdatedAt(LocalDateTime.now());

        inventoryRepository.save(source);

        addMovement(
                source,
                transfer,
                MovementType.TRANSFER_OUT,
                quantity);

        // Add received stock to buyer inventory.
        Long buyerShopId = transfer.getBuyerShop().getId();
        Long productId = source.getProduct().getId();

        Inventory destination = inventoryRepository
                .findByShopAndProductForUpdate(buyerShopId, productId)
                .orElse(null);

        if (destination == null) {

            destination = new Inventory();
            destination.setShop(transfer.getBuyerShop());
            destination.setProduct(source.getProduct());
            destination.setQuantity(quantity);
            destination.setReservedQuantity(0);
            destination.setSurplusQuantity(0);
            destination.setPurchasePrice(transfer.getUnitPrice());
            destination.setSellingPrice(source.getSellingPrice());
            destination.setExpiryDate(source.getExpiryDate());
            destination.setConditionStatus(source.getConditionStatus());

        } else {

            destination.setQuantity(
                    destination.getQuantity() + quantity);

            destination.setPurchasePrice(transfer.getUnitPrice());
        }

        destination.setUpdatedAt(LocalDateTime.now());

        destination = inventoryRepository.save(destination);

        addMovement(
                destination,
                transfer,
                MovementType.TRANSFER_IN,
                quantity);

        transfer.setStatus(TransferStatus.COMPLETED);
        transfer.setCompletedAt(LocalDateTime.now());
    }

    @Transactional
    public TransferResponse cancelTransfer(Long transferId) {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        Transfer transfer = transferRepository.findByIdForUpdate(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        boolean isSeller = transfer.getSellerShop().getId()
                .equals(shop.getId());

        boolean isBuyer = transfer.getBuyerShop().getId()
                .equals(shop.getId());

        if (!isSeller && !isBuyer) {
            throw new BadRequestException(
                    "You cannot cancel this transfer");
        }

        if (transfer.getStatus() != TransferStatus.AWAITING_CONFIRMATION) {
            throw new ConflictException(
                    "Only pending transfers can be cancelled");
        }

        Inventory source = inventoryRepository.findByIdForUpdate(
                transfer.getOffer().getMatch().getInventory().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inventory not found"));

        int quantity = transfer.getQuantity();

        if (source.getReservedQuantity() < quantity) {
            throw new ConflictException(
                    "Reserved quantity is inconsistent");
        }

        source.setReservedQuantity(
                source.getReservedQuantity() - quantity);
        source.setUpdatedAt(LocalDateTime.now());

        inventoryRepository.save(source);

        addMovement(
                source,
                transfer,
                MovementType.RELEASE,
                quantity);

        transfer.setStatus(TransferStatus.CANCELLED);

        return toResponse(transferRepository.save(transfer));
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransfer(Long transferId) {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        if (!transfer.getSellerShop().getId().equals(shop.getId())
                && !transfer.getBuyerShop().getId().equals(shop.getId())) {

            throw new BadRequestException(
                    "You cannot view this transfer");
        }

        return toResponse(transfer);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> getMyTransfers() {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        List<Transfer> transfers;

        if (user.getRole() == Role.SELLER) {
            transfers = transferRepository.findBySellerShop_Id(shop.getId());
        } else if (user.getRole() == Role.BUYER) {
            transfers = transferRepository.findByBuyerShop_Id(shop.getId());
        } else {
            throw new BadRequestException(
                    "Only buyers and sellers can view transfers");
        }

        return transfers.stream()
                .map(this::toResponse)
                .toList();
    }
}
