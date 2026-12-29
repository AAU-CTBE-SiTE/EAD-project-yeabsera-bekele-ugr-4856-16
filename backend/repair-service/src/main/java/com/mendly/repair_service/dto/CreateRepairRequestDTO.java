
package com.mendly.repair_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateRepairRequestDTO(

        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotBlank(message = "Device category is required")
        String category,

        @NotBlank(message = "Device brand is required")
        String brand,

        @NotBlank(message = "Device model is required")
        String model,

        @NotBlank(message = "Problem description is required")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String problemDescription

) {
}
