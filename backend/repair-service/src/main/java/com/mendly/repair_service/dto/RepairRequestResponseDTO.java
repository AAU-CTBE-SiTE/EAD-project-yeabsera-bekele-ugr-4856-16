
package com.mendly.repair.dto;

import com.mendly.repair.entity.RepairStatus;

import java.time.LocalDateTime;

public record RepairRequestResponseDTO(
        Long id,
        Long customerId,
        Long technicianId,
        Long deviceId,
        String category,
        String brand,
        String model,
        String problemDescription,
        RepairStatus status,
        LocalDateTime createdAt
) {
}