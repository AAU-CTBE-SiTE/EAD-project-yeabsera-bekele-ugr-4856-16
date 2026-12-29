
package com.mendly.repair_service.controller;

import com.mendly.repair_service.dto.CreateRepairRequestDTO;
import com.mendly.repair_service.dto.RepairRequestResponseDTO;
import com.mendly.repair_service.service.RepairRequestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repairs")
public class RepairRequestController {

    private final RepairRequestService repairRequestService;

    public RepairRequestController(
            RepairRequestService repairRequestService) {

        this.repairRequestService = repairRequestService;
    }

    // Submit a repair request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairRequestResponseDTO createRequest(
            @Valid @RequestBody CreateRepairRequestDTO requestDTO) {

        return repairRequestService.createRequest(requestDTO);
    }

    // Get a specific repair request
    @GetMapping("/{id}")
    public RepairRequestResponseDTO getRequestById(
            @PathVariable Long id) {

        return repairRequestService.getRequestById(id);
    }

    // Get customer repair requests
    @GetMapping("/customer/{customerId}")
    public List<RepairRequestResponseDTO> getCustomerRequests(
            @PathVariable Long customerId) {

        return repairRequestService.getCustomerRequests(customerId);
    }

    // Get technician's assigned requests
    @GetMapping("/technician/{technicianId}")
    public List<RepairRequestResponseDTO> getTechnicianRequests(
            @PathVariable Long technicianId) {

        return repairRequestService.getTechnicianRequests(technicianId);
    }

    // Assign technician
    @PatchMapping("/{requestId}/assign/{technicianId}")
    public RepairRequestResponseDTO assignTechnician(
            @PathVariable Long requestId,
            @PathVariable Long technicianId) {

        return repairRequestService.assignTechnician(
                requestId, technicianId
        );
    }
}
