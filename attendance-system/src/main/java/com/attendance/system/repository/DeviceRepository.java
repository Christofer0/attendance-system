package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.Device;
import com.attendance.system.model.enums.DeviceStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    /**
     * Ambil device aktif milik satu karyawan.
     * Seharusnya hanya ada satu device aktif per karyawan.
     */
    Optional<Device> findByEmployeeIdAndStatus(UUID employeeId, DeviceStatus status);

    /**
     * Cek device berdasarkan device_id hardware (ANDROID_ID / IDFV).
     */
    Optional<Device> findByDeviceIdAndStatus(String deviceId, DeviceStatus status);

    /**
     * Riwayat semua perangkat (aktif + revoked) milik satu karyawan.
     */
    List<Device> findByEmployeeIdOrderByRegisteredAtDesc(UUID employeeId);

    boolean existsByEmployeeIdAndStatus(UUID employeeId, DeviceStatus status);

    boolean existsByDeviceIdAndStatus(String deviceId, DeviceStatus status);
}