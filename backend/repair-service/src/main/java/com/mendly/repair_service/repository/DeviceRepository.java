
package com.mendly.repair_service.repository;

import com.mendly.repair_service.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long> {
}