
package com.stockloop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stockloop.enums.MatchStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "rescue_matches")
public class RescueMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demand_id", nullable = false)
    private DemandRecord demand;

    @Column(precision = 5, scale = 2)
    private BigDecimal matchScore;

    private Integer recommendedQuantity;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status = MatchStatus.NEW;

    private LocalDateTime createdAt = LocalDateTime.now();

    public RescueMatch() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public DemandRecord getDemand() { return demand; }
    public void setDemand(DemandRecord demand) { this.demand = demand; }

    public BigDecimal getMatchScore() { return matchScore; }
    public void setMatchScore(BigDecimal matchScore) {
        this.matchScore = matchScore;
    }

    public Integer getRecommendedQuantity() { return recommendedQuantity; }
    public void setRecommendedQuantity(Integer recommendedQuantity) {
        this.recommendedQuantity = recommendedQuantity;
    }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
