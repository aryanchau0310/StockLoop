
package com.stockloop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.TransferStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offer_id", nullable = false, unique = true)
    private Offer offer;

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
    private BigDecimal totalValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus status =
            TransferStatus.AWAITING_CONFIRMATION;

    private boolean sellerConfirmed = false;

    private boolean buyerConfirmed = false;

    private LocalDateTime completedAt;

    public Transfer() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Offer getOffer() { return offer; }
    public void setOffer(Offer offer) { this.offer = offer; }

    public Shop getSellerShop() { return sellerShop; }
    public void setSellerShop(Shop sellerShop) {
        this.sellerShop = sellerShop;
    }

    public Shop getBuyerShop() { return buyerShop; }
    public void setBuyerShop(Shop buyerShop) {
        this.buyerShop = buyerShop;
    }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) {
        this.status = status;
    }

    public boolean isSellerConfirmed() { return sellerConfirmed; }
    public void setSellerConfirmed(boolean sellerConfirmed) {
        this.sellerConfirmed = sellerConfirmed;
    }

    public boolean isBuyerConfirmed() { return buyerConfirmed; }
    public void setBuyerConfirmed(boolean buyerConfirmed) {
        this.buyerConfirmed = buyerConfirmed;
    }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
