
package com.stockloop.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockloop.dto.request.CounterOfferRequest;
import com.stockloop.dto.request.OfferRequest;
import com.stockloop.dto.response.OfferResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.DemandRecord;
import com.stockloop.entity.Inventory;
import com.stockloop.entity.Offer;
import com.stockloop.entity.RescueMatch;
import com.stockloop.entity.Shop;
import com.stockloop.enums.DemandStatus;
import com.stockloop.enums.MatchStatus;
import com.stockloop.enums.OfferStatus;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ResourceNotFoundException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.RescueMatchRepository;
import com.stockloop.repository.OfferRepository;
import com.stockloop.repository.ShopRepository;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final RescueMatchRepository matchRepository;
    private final AppUserRepository userRepository;
    private final ShopRepository shopRepository;

    public OfferService(
            OfferRepository offerRepository,
            RescueMatchRepository matchRepository,
            AppUserRepository userRepository,
            ShopRepository shopRepository) {
        this.offerRepository = offerRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    private AppUser getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private Shop getCurrentShop(AppUser user) {
        return shopRepository.findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Shop not found"));
    }

    private RescueMatch getMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Match not found"));
    }

    private Offer getBuyerOffer(Long id, Long shopId) {
        return offerRepository.findByIdAndBuyerShop_Id(id, shopId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found"));
    }

    private Offer getSellerOffer(Long id, Long shopId) {
        return offerRepository.findByIdAndSellerShop_Id(id, shopId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found"));
    }

    @Transactional
    public OfferResponse createOffer(OfferRequest request) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can create offers");
        }

        Shop buyerShop = getCurrentShop(user);
        RescueMatch match = getMatch(request.matchId());

        if (!match.getDemand().getShop().getId()
                .equals(buyerShop.getId())) {
            throw new BadRequestException(
                    "This match does not belong to your shop");
        }

        if (match.getStatus() == MatchStatus.CLOSED) {
            throw new BadRequestException("This match is closed");
        }

        DemandRecord demand = match.getDemand();
        Inventory inventory = match.getInventory();

        validateOffer(
                request.quantity(),
                request.unitPrice(),
                demand,
                inventory);

        Offer offer = new Offer();
        offer.setMatch(match);
        offer.setSellerShop(inventory.getShop());
        offer.setBuyerShop(buyerShop);
        offer.setQuantity(request.quantity());
        offer.setUnitPrice(request.unitPrice());
        offer.setTotalPrice(
                request.unitPrice().multiply(
                        BigDecimal.valueOf(request.quantity()))
                        .setScale(2, RoundingMode.HALF_UP));
        offer.setStatus(OfferStatus.PENDING);
        offer.setCreatedBy(user);

        match.setStatus(MatchStatus.OFFERED);

        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<OfferResponse> getSentOffers() {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException("Only buyers can view sent offers");
        }

        Shop shop = getCurrentShop(user);

        return offerRepository
                .findByBuyerShop_IdOrderByCreatedAtDesc(shop.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OfferResponse> getReceivedOffers() {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only sellers can view received offers");
        }

        Shop shop = getCurrentShop(user);

        return offerRepository
                .findBySellerShop_IdOrderByCreatedAtDesc(shop.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OfferResponse getOfferById(Long id) {

        AppUser user = getCurrentUser();
        Shop shop = getCurrentShop(user);

        Offer offer;

        if (user.getRole() == Role.BUYER) {
            offer = getBuyerOffer(id, shop.getId());
        } else if (user.getRole() == Role.SELLER) {
            offer = getSellerOffer(id, shop.getId());
        } else {
            throw new BadRequestException(
                    "Admins should use admin analytics");
        }

        return toResponse(offer);
    }


@Transactional
public OfferResponse acceptOffer(Long id) {

    AppUser user = getCurrentUser();
    Shop shop = getCurrentShop(user);

    Offer offer;

    if (user.getRole() == Role.SELLER) {

        // Seller accepts the buyer's original offer.
        offer = getSellerOffer(id, shop.getId());

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException(
                "Only pending offers can be accepted by the seller"
            );
        }

    } else if (user.getRole() == Role.BUYER) {

        // Buyer accepts the seller's counter offer.
        offer = getBuyerOffer(id, shop.getId());

        if (offer.getStatus() != OfferStatus.COUNTERED) {
            throw new BadRequestException(
                "Only seller counter offers can be accepted by the buyer"
            );
        }

    } else {
        throw new BadRequestException(
            "Only sellers and buyers can accept offers"
        );
    }

    validateOffer(
        offer.getQuantity(),
        offer.getUnitPrice(),
        offer.getMatch().getDemand(),
        offer.getMatch().getInventory()
    );

    offer.setStatus(OfferStatus.ACCEPTED);

    return toResponse(offerRepository.save(offer));
}

    @Transactional
    public OfferResponse rejectOffer(Long id) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only sellers can reject offers");
        }

        Shop shop = getCurrentShop(user);
        Offer offer = getSellerOffer(id, shop.getId());

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending offers can be rejected");
        }

        offer.setStatus(OfferStatus.REJECTED);

        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse counterOffer(
            Long id, CounterOfferRequest request) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only sellers can make counter offers");
        }

        Shop shop = getCurrentShop(user);
        Offer offer = getSellerOffer(id, shop.getId());

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending offers can be countered");
        }

        validateOffer(
                request.quantity(),
                request.unitPrice(),
                offer.getMatch().getDemand(),
                offer.getMatch().getInventory());

        offer.setQuantity(request.quantity());
        offer.setUnitPrice(request.unitPrice());
        offer.setTotalPrice(
                request.unitPrice().multiply(
                        BigDecimal.valueOf(request.quantity()))
                        .setScale(2, RoundingMode.HALF_UP));
        offer.setStatus(OfferStatus.COUNTERED);
        offer.setCreatedBy(user);

        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse cancelOffer(Long id) {

        AppUser user = getCurrentUser();

        if (user.getRole() != Role.BUYER) {
            throw new BadRequestException(
                    "Only buyers can cancel offers");
        }

        Shop shop = getCurrentShop(user);
        Offer offer = getBuyerOffer(id, shop.getId());

        if (offer.getStatus() != OfferStatus.PENDING
                && offer.getStatus() != OfferStatus.COUNTERED) {
            throw new BadRequestException(
                    "This offer cannot be cancelled");
        }

        offer.setStatus(OfferStatus.CANCELLED);

        return toResponse(offerRepository.save(offer));
    }

    private void validateOffer(
            Integer quantity,
            BigDecimal unitPrice,
            DemandRecord demand,
            Inventory inventory) {

        if (demand.getStatus() != DemandStatus.ACTIVE) {
            throw new BadRequestException(
                    "Buyer demand is no longer active");
        }

        if (quantity > demand.getRequiredQuantity()) {
            throw new BadRequestException(
                    "Offer quantity exceeds buyer demand");
        }

        int availableSurplus = Math.min(
                inventory.getSurplusQuantity(),
                inventory.getAvailableQuantity());

        if (quantity > availableSurplus) {
            throw new BadRequestException(
                    "Offer quantity exceeds available surplus stock");
        }

        if (unitPrice.compareTo(demand.getMaxPrice()) > 0) {
            throw new BadRequestException(
                    "Offer price exceeds buyer maximum price");
        }

        if (inventory.getSellingPrice() == null
                || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid offer price");
        }
    }

    private OfferResponse toResponse(Offer offer) {

        RescueMatch match = offer.getMatch();

        return new OfferResponse(
                offer.getId(),
                match.getId(),
                match.getInventory().getId(),
                match.getDemand().getId(),
                match.getInventory().getProduct().getProductName(),
                offer.getSellerShop().getShopName(),
                offer.getBuyerShop().getShopName(),
                offer.getQuantity(),
                offer.getUnitPrice(),
                offer.getTotalPrice(),
                offer.getStatus(),
                offer.getCreatedBy().getName(),
                offer.getCreatedAt()
        );
    }
}
