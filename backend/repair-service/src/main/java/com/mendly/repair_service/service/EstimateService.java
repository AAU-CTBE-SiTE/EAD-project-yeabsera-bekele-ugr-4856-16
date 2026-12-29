package com.mendly.repair_service.service;

import com.mendly.repair_service.dto.CreateEstimateDTO;
import com.mendly.repair_service.dto.EstimateResponseDTO;
import com.mendly.repair_service.entity.*;
import com.mendly.repair_service.repository.RepairEstimateRepository;
import com.mendly.repair_service.repository.RepairRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EstimateService {

    private final RepairEstimateRepository estimateRepository;
    private final RepairRequestRepository repairRequestRepository;

    public EstimateService(
            RepairEstimateRepository estimateRepository,
            RepairRequestRepository repairRequestRepository) {

        this.estimateRepository = estimateRepository;
        this.repairRequestRepository = repairRequestRepository;
    }

    // Technician submits an estimate
    @Transactional
    public EstimateResponseDTO createEstimate(
            Long repairRequestId,
            Long technicianId,
            CreateEstimateDTO dto) {

        RepairRequest request = repairRequestRepository
                .findById(repairRequestId)
                .orElseThrow(() ->
                        new RuntimeException("Repair request not found"));

        // Verify technician assignment
        if (request.getTechnicianId() == null ||
                !request.getTechnicianId().equals(technicianId)) {
            throw new IllegalStateException(
                    "You are not assigned to this repair");
        }

        // Estimate can only be submitted during review
        if (request.getStatus() != RepairStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Repair request is not ready for an estimate");
        }

        RepairEstimate estimate = new RepairEstimate();

        estimate.setRepairRequest(request);
        estimate.setEstimatedCost(dto.getEstimatedCost());
        estimate.setDescription(dto.getDescription());
        estimate.setEstimatedDays(dto.getEstimatedDays());

        RepairEstimate saved = estimateRepository.save(estimate);

        request.setStatus(RepairStatus.ESTIMATE_SENT);
        repairRequestRepository.save(request);

        return new EstimateResponseDTO(saved);
    }

    // Customer views the latest estimate
    @Transactional(readOnly = true)
    public EstimateResponseDTO getEstimate(Long repairRequestId) {

        RepairEstimate estimate = estimateRepository
                .findFirstByRepairRequestIdOrderByCreatedAtDesc(
                        repairRequestId)
                .orElseThrow(() ->
                        new RuntimeException("Estimate not found"));

        return new EstimateResponseDTO(estimate);
    }

    // Customer approves estimate
    @Transactional
    public EstimateResponseDTO approveEstimate(
            Long repairRequestId,
            Long customerId) {

        RepairRequest request = findRepairRequest(repairRequestId);

        verifyCustomer(request, customerId);

        RepairEstimate estimate = getLatestEstimate(repairRequestId);

        verifyPending(estimate);

        estimate.setDecision(EstimateDecision.APPROVED);
        estimate.setDecidedAt(LocalDateTime.now());

        request.setStatus(RepairStatus.APPROVED);

        estimateRepository.save(estimate);
        repairRequestRepository.save(request);

        return new EstimateResponseDTO(estimate);
    }

    // Customer rejects estimate
    @Transactional
    public EstimateResponseDTO rejectEstimate(
            Long repairRequestId,
            Long customerId) {

        RepairRequest request = findRepairRequest(repairRequestId);

        verifyCustomer(request, customerId);

        RepairEstimate estimate = getLatestEstimate(repairRequestId);

        verifyPending(estimate);

        estimate.setDecision(EstimateDecision.REJECTED);
        estimate.setDecidedAt(LocalDateTime.now());

        request.setStatus(RepairStatus.REJECTED);

        estimateRepository.save(estimate);
        repairRequestRepository.save(request);

        return new EstimateResponseDTO(estimate);
    }

    private RepairRequest findRepairRequest(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Repair request not found"));
    }

    private RepairEstimate getLatestEstimate(Long requestId) {
        return estimateRepository
                .findFirstByRepairRequestIdOrderByCreatedAtDesc(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Estimate not found"));
    }

    private void verifyCustomer(
            RepairRequest request,
            Long customerId) {

        if (!request.getCustomerId().equals(customerId)) {
            throw new IllegalStateException(
                    "You cannot access another customer's repair");
        }
    }

    private void verifyPending(RepairEstimate estimate) {

        if (estimate.getDecision() != EstimateDecision.PENDING) {
            throw new IllegalStateException(
                    "This estimate has already been decided");
        }
    }
}