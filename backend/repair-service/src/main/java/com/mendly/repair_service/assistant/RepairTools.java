package com.mendly.repair_service.assistant;

import com.mendly.repair_service.dto.RepairRequestResponseDTO;
import com.mendly.repair_service.repository.RepairRequestRepository;
import com.mendly.repair_service.service.RepairRequestService;
import org.springframework.ai.tool.annotation.Tool;
import java.util.List;
import java.util.Set;

// Created per request. The model never chooses the user ID.
class RepairTools {
    private static final Set<String> CLOSED = Set.of("COMPLETED", "REJECTED", "CANCELLED");
    private final RepairRequestRepository repository;
    private final RepairRequestService service;
    private final Long userId;
    private final boolean technician;

    RepairTools(RepairRequestRepository repository, RepairRequestService service, Long userId, boolean technician) {
        this.repository = repository;
        this.service = service;
        this.userId = userId;
        this.technician = technician;
    }

    @Tool(description = "Current status and details of the signed-in user's active repairs")
    public List<RepairRequestResponseDTO> activeRepairs() {
        return mine(false);
    }

    @Tool(description = "The signed-in user's finished repair history: completed, rejected or cancelled")
    public List<RepairRequestResponseDTO> repairHistory() {
        return mine(true);
    }

    private List<RepairRequestResponseDTO> mine(boolean closed) {
        return repository.findAll().stream()
                .filter(r -> userId.equals(technician ? r.getTechnicianId() : r.getCustomerId()))
                .filter(r -> CLOSED.contains(r.getStatus().name()) == closed)
                .map(r -> service.getRequestById(r.getId()))
                .toList();
    }
}
