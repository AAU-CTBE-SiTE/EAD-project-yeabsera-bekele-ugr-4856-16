
package com.mendly.repair_service.service;

import com.mendly.repair_service.dto.CreateRepairRequestDTO;
import com.mendly.repair_service.dto.RepairRequestResponseDTO;
import com.mendly.repair_service.entity.Device;
import com.mendly.repair_service.entity.RepairRequest;
import com.mendly.repair_service.repository.DeviceRepository;
import com.mendly.repair_service.repository.RepairRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepairRequestService {

    private final DeviceRepository deviceRepository;
    private final RepairRequestRepository repairRequestRepository;

    public RepairRequestService(
            DeviceRepository deviceRepository,
            RepairRequestRepository repairRequestRepository) {

        this.deviceRepository = deviceRepository;
        this.repairRequestRepository = repairRequestRepository;
    }

    // Customer submits a repair request
    @Transactional
    public RepairRequestResponseDTO createRequest(
            CreateRepairRequestDTO requestDTO) {

        Device device = new Device(
                requestDTO.category(),
                requestDTO.brand(),
                requestDTO.model()
        );

        Device savedDevice = deviceRepository.save(device);

        RepairRequest repairRequest = new RepairRequest();

        repairRequest.setCustomerId(requestDTO.customerId());
        repairRequest.setDevice(savedDevice);
        repairRequest.setProblemDescription(
                requestDTO.problemDescription()
        );

        RepairRequest savedRequest =
                repairRequestRepository.save(repairRequest);

        return convertToDTO(savedRequest);
    }

    // Retrieve a specific repair request
    @Transactional(readOnly = true)
    public RepairRequestResponseDTO getRequestById(Long id) {

        RepairRequest request = repairRequestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Repair request not found: " + id)
                );

        return convertToDTO(request);
    }

    // Retrieve requests belonging to a customer
    @Transactional(readOnly = true)
    public List<RepairRequestResponseDTO> getCustomerRequests(
            Long customerId) {

        return repairRequestRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Retrieve requests assigned to a technician
    @Transactional(readOnly = true)
    public List<RepairRequestResponseDTO> getTechnicianRequests(
            Long technicianId) {

        return repairRequestRepository.findByTechnicianId(technicianId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Assign a technician to a repair request
    @Transactional
    public RepairRequestResponseDTO assignTechnician(
            Long requestId, Long technicianId) {

        RepairRequest request = repairRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Repair request not found: " + requestId)
                );

        if (request.getTechnicianId() != null) {
            throw new IllegalStateException(
                    "This repair request already has a technician assigned"
            );
        }

        request.setTechnicianId(technicianId);

        return convertToDTO(repairRequestRepository.save(request));
    }

    // Convert entity into response DTO
    private RepairRequestResponseDTO convertToDTO(
            RepairRequest request) {

        Device device = request.getDevice();

        return new RepairRequestResponseDTO(
                request.getId(),
                request.getCustomerId(),
                request.getTechnicianId(),
                device.getId(),
                device.getCategory(),
                device.getBrand(),
                device.getModel(),
                request.getProblemDescription(),
                request.getStatus(),
                request.getCreatedAt()
        );
    }
}
