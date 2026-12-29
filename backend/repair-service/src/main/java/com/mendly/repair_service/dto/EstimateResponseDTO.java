package com.mendly.repair_service.dto;

import com.mendly.repair_service.entity.RepairEstimate;
import com.mendly.repair_service.entity.EstimateDecision;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EstimateResponseDTO {

    private Long id;
    private Long repairRequestId;
    private BigDecimal estimatedCost;
    private String description;
    private Integer estimatedDays;
    private EstimateDecision decision;
    private LocalDateTime createdAt;
    private LocalDateTime decidedAt;

    public EstimateResponseDTO(RepairEstimate estimate) {
        this.id = estimate.getId();
        this.repairRequestId = estimate.getRepairRequest().getId();
        this.estimatedCost = estimate.getEstimatedCost();
        this.description = estimate.getDescription();
        this.estimatedDays = estimate.getEstimatedDays();
        this.decision = estimate.getDecision();
        this.createdAt = estimate.getCreatedAt();
        this.decidedAt = estimate.getDecidedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getRepairRequestId() {
        return repairRequestId;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public String getDescription() {
        return description;
    }

    public Integer getEstimatedDays() {
        return estimatedDays;
    }

    public EstimateDecision getDecision() {
        return decision;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}