
package com.stockloop.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.request.DemandRequest;
import com.stockloop.dto.response.DemandResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.DemandRecord;
import com.stockloop.entity.Product;
import com.stockloop.entity.Shop;
import com.stockloop.enums.DemandStatus;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.DemandRecordRepository;
import com.stockloop.repository.ProductRepository;
import com.stockloop.repository.ShopRepository;

@Service
public class DemandService {

    private final DemandRecordRepository demandRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public DemandService(
            DemandRecordRepository demandRepository,
            ProductRepository productRepository,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {
        this.demandRepository = demandRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    private Shop getBuyerShop() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        AppUser user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can manage demand requests");
        }

        return shopRepository.findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Buyer shop not found"));
    }

    private DemandRecord getOwnedDemand(Long id, Long shopId) {
        return demandRepository.findByIdAndShop_Id(id, shopId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demand not found for this buyer"));
    }

    @Transactional
    public DemandResponse createDemand(DemandRequest request) {

        Shop shop = getBuyerShop();

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        DemandRecord demand = new DemandRecord();
        demand.setShop(shop);
        demand.setProduct(product);
        demand.setRequiredQuantity(request.requiredQuantity());
        demand.setMaxPrice(request.maxPrice());
        demand.setStatus(DemandStatus.ACTIVE);

        return toResponse(demandRepository.save(demand));
    }

    @Transactional(readOnly = true)
    public List<DemandResponse> getMyDemands() {

        Shop shop = getBuyerShop();

        return demandRepository.findByShop_Id(shop.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DemandResponse getDemandById(Long id) {

        Shop shop = getBuyerShop();

        return toResponse(getOwnedDemand(id, shop.getId()));
    }

    @Transactional
    public DemandResponse updateDemand(Long id, DemandRequest request) {

        Shop shop = getBuyerShop();
        DemandRecord demand = getOwnedDemand(id, shop.getId());

        if (demand.getStatus() != DemandStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only active demands can be updated");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        demand.setProduct(product);
        demand.setRequiredQuantity(request.requiredQuantity());
        demand.setMaxPrice(request.maxPrice());

        return toResponse(demandRepository.save(demand));
    }

    @Transactional
    public DemandResponse cancelDemand(Long id) {

        Shop shop = getBuyerShop();
        DemandRecord demand = getOwnedDemand(id, shop.getId());

        if (demand.getStatus() != DemandStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only active demands can be cancelled");
        }

        demand.setStatus(DemandStatus.CANCELLED);

        return toResponse(demandRepository.save(demand));
    }

    private DemandResponse toResponse(DemandRecord demand) {

        return new DemandResponse(
                demand.getId(),
                demand.getProduct().getId(),
                demand.getProduct().getProductName(),
                demand.getProduct().getBrand(),
                demand.getRequiredQuantity(),
                demand.getMaxPrice(),
                demand.getStatus(),
                demand.getCreatedAt()
        );
    }
}
