
package com.mendly.repair_service.repository;

import com.mendly.repair_service.entity.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairRequestRepository
        extends JpaRepository<RepairRequest, Long> {

    List<RepairRequest> findByCustomerId(Long customerId);

    List<RepairRequest> findByTechnicianId(Long technicianId);
}