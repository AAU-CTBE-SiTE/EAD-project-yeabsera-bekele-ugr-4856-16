package com.mendly.ai;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "repair-service", url = "${repair.url}")
public interface RepairClient {
    record Repair(Long id, Long customerId, Long technicianId, String brand, String model,
                  String problemDescription, String status) {}
    record Estimate(BigDecimal estimatedCost, Integer estimatedDays, String description) {}

    @GetMapping("/api/repairs/customer/{id}")
    List<Repair> customer(@PathVariable("id") Long id);

    @GetMapping("/api/repairs/technician/{id}")
    List<Repair> technician(@PathVariable("id") Long id);

    @GetMapping("/api/repairs/{id}/estimates")
    Estimate estimate(@PathVariable("id") Long id);
}
