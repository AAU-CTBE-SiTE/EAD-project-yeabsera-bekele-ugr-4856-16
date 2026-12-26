package com.mendly.repair.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class CreateEstimateDTO {

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.01", message = "Cost must be greater than zero")
    private BigDecimal estimatedCost;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Estimated days are required")
    @Positive(message = "Estimated days must be positive")
    private Integer estimatedDays;

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEstimatedDays() {
        return estimatedDays;
    }

    public void setEstimatedDays(Integer estimatedDays) {
        this.estimatedDays = estimatedDays;
    }
}