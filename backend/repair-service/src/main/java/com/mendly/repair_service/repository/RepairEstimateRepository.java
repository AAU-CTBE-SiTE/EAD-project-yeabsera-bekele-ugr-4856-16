package com.mendly.repair_service.repository;

import com.mendly.repair_service.entity.RepairEstimate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepairEstimateRepository
        extends JpaRepository<RepairEstimate, Long> {

    List<RepairEstimate> findByRepairRequestId(Long repairRequestId);

    Optional<RepairEstimate>
    findFirstByRepairRequestIdOrderByCreatedAtDesc(Long repairRequestId);
}