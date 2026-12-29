package com.mendly.repair_service.controller;

import com.mendly.repair_service.dto.RepairRequestResponseDTO;
import com.mendly.repair_service.entity.RepairStatus;
import com.mendly.repair_service.repository.RepairRequestRepository;
import com.mendly.repair_service.service.RepairRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class WorkflowController {
    private final RepairRequestRepository repository;
    private final RepairRequestService service;

    public WorkflowController(RepairRequestRepository repository, RepairRequestService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/api/repairs/unassigned")
    @Transactional(readOnly = true)
    public List<RepairRequestResponseDTO> unassigned() {
        return repository.findAll().stream()
                .filter(r -> r.getTechnicianId() == null)
                .map(r -> service.getRequestById(r.getId()))
                .toList();
    }

    @PatchMapping("/api/repairs/{id}/status/{next}")
    @Transactional
    public RepairRequestResponseDTO move(@PathVariable Long id, @PathVariable RepairStatus next,
                                         @RequestHeader("X-User-Id") Long technicianId) {
        var request = repository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Repair not found"));
        if (!technicianId.equals(request.getTechnicianId()))
            throw new IllegalStateException("You are not assigned to this repair");
        boolean allowed = switch (request.getStatus()) {
            case SUBMITTED -> next == RepairStatus.UNDER_REVIEW;
            case APPROVED -> next == RepairStatus.IN_PROGRESS;
            case IN_PROGRESS -> next == RepairStatus.WAITING_FOR_PARTS || next == RepairStatus.READY_FOR_PICKUP;
            case WAITING_FOR_PARTS -> next == RepairStatus.IN_PROGRESS;
            case READY_FOR_PICKUP -> next == RepairStatus.COMPLETED;
            default -> false;
        };
        if (!allowed) throw new IllegalStateException("That status change is not allowed");
        request.setStatus(next);
        return service.getRequestById(id);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> error(IllegalStateException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}
