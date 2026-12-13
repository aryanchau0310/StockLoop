
package com.stockloop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.OfferStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "offers")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private RescueMatch match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_shop_id", nullable = false)
    private Shop sellerShop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_shop_id", nullable = false)
    private Shop buyerShop;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferStatus status = OfferStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private AppUser createdBy;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Offer() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public RescueMatch getMatch() { return match; }
    public void setMatch(RescueMatch match) { this.match = match; }

    public Shop getSellerShop() { return sellerShop; }
    public void setSellerShop(Shop sellerShop) { this.sellerShop = sellerShop; }

    public Shop getBuyerShop() { return buyerShop; }
    public void setBuyerShop(Shop buyerShop) { this.buyerShop = buyerShop; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public OfferStatus getStatus() { return status; }
    public void setStatus(OfferStatus status) { this.status = status; }

    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
