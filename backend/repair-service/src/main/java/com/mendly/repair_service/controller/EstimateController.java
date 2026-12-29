package com.mendly.repair_service.controller;

import com.mendly.repair_service.dto.CreateEstimateDTO;
import com.mendly.repair_service.dto.EstimateResponseDTO;
import com.mendly.repair_service.service.EstimateService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/repairs")
public class EstimateController {

    private final EstimateService estimateService;

    public EstimateController(EstimateService estimateService) {
        this.estimateService = estimateService;
    }

    // Technician submits estimate
    @PostMapping("/{repairRequestId}/estimates")
    public ResponseEntity<EstimateResponseDTO> createEstimate(
            @PathVariable Long repairRequestId,
            @RequestHeader("X-User-Id") Long technicianId,
            @Valid @RequestBody CreateEstimateDTO dto) {

        EstimateResponseDTO response =
                estimateService.createEstimate(
                        repairRequestId, technicianId, dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Customer views estimate
    @GetMapping("/{repairRequestId}/estimates")
    public ResponseEntity<EstimateResponseDTO> getEstimate(
            @PathVariable Long repairRequestId) {

        return ResponseEntity.ok(
                estimateService.getEstimate(repairRequestId));
    }

    // Customer approves estimate
    @PutMapping("/{repairRequestId}/estimates/approve")
    public ResponseEntity<EstimateResponseDTO> approveEstimate(
            @PathVariable Long repairRequestId,
            @RequestHeader("X-User-Id") Long customerId) {

        return ResponseEntity.ok(
                estimateService.approveEstimate(
                        repairRequestId, customerId));
    }

    // Customer rejects estimate
    @PutMapping("/{repairRequestId}/estimates/reject")
    public ResponseEntity<EstimateResponseDTO> rejectEstimate(
            @PathVariable Long repairRequestId,
            @RequestHeader("X-User-Id") Long customerId) {

        return ResponseEntity.ok(
                estimateService.rejectEstimate(
                        repairRequestId, customerId));
    }
}