package com.gaurav.warmAdDeliver.repo.dim;

import com.gaurav.warmAdDeliver.entity.dim.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device,Integer> {
    Optional<Device> findByCode(String code);
}
