
package com.stockloop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "ai_recommendations")
public class AIRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @Column(nullable = false, length = 50)
    private String recommendationType;

    @Column(columnDefinition = "TEXT")
    private String recommendationText;

    private Double confidence;

    private String modelName;

    private LocalDateTime createdAt = LocalDateTime.now();

    public AIRecommendation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public String getRecommendationType() {
        return recommendationType;
    }

    public void setRecommendationType(String recommendationType) {
        this.recommendationType = recommendationType;
    }

    public String getRecommendationText() {
        return recommendationText;
    }

    public void setRecommendationText(String recommendationText) {
        this.recommendationText = recommendationText;
    }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
