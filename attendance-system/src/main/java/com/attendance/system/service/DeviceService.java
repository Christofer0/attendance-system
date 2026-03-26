package com.attendance.system.service;

import com.attendance.system.dto.request.device.DeviceRequest;
import com.attendance.system.dto.response.device.DeviceResponse;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.DeviceMapper;
import com.attendance.system.model.entities.Device;
import com.attendance.system.model.entities.Employee;
import com.attendance.system.model.entities.User;
import com.attendance.system.model.enums.DeviceStatus;
import com.attendance.system.repository.DeviceRepository;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.repository.UserRepository;
import com.attendance.system.security.jwt.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository    deviceRepository;
    private final EmployeeRepository  employeeRepository;
    private final UserRepository      userRepository;
    private final DeviceMapper        deviceMapper;

    @Transactional(readOnly = true)
    public List<DeviceResponse> findByEmployee(UUID employeeId) {
        return deviceRepository.findByEmployeeIdOrderByRegisteredAtDesc(employeeId)
                .stream().map(deviceMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DeviceResponse findActiveByEmployee(UUID employeeId) {
        return deviceRepository.findByEmployeeIdAndStatus(employeeId, DeviceStatus.active)
                .map(deviceMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tidak ada perangkat aktif untuk karyawan ini"));
    }

    @Transactional(readOnly = true)
    public DeviceResponse findMyDevice(UserPrincipal principal) {
        Employee employee = employeeRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Data karyawan tidak ditemukan"));
        return findActiveByEmployee(employee.getId());
    }

    @Transactional
    public DeviceResponse register(DeviceRequest request) {
        Employee employee = employeeRepository.findByIdAndIsActiveTrue(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan tidak ditemukan"));

        if (deviceRepository.existsByEmployeeIdAndStatus(employee.getId(), DeviceStatus.active))
            throw new ConflictException("Karyawan sudah memiliki perangkat aktif, revoke perangkat lama terlebih dahulu");

        if (deviceRepository.existsByDeviceIdAndStatus(request.getDeviceId(), DeviceStatus.active))
            throw new ConflictException("Perangkat ini sudah terdaftar dan aktif di akun lain");

        Device saved = deviceRepository.saveAndFlush(Device.builder()
                .employee(employee)
                .deviceId(request.getDeviceId())
                .deviceName(request.getDeviceName())
                .platform(request.getPlatform())
                .osVersion(request.getOsVersion())
                .appVersion(request.getAppVersion())
                .fcmToken(request.getFcmToken())
                .status(DeviceStatus.active)
                .build());

        log.info("Device terdaftar: {} | employee: {}", saved.getDeviceId(), employee.getFullName());
        return deviceMapper.toResponse(saved);
    }

    @Transactional
    public void revoke(UUID deviceId, UUID revokedByUserId, String reason) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device tidak ditemukan"));

        User revokedBy = userRepository.findById(revokedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        device.setStatus(DeviceStatus.revoked);
        device.setRevokedAt(OffsetDateTime.now());
        device.setRevokedBy(revokedBy);
        device.setRevokeReason(reason);
        deviceRepository.saveAndFlush(device);

        log.info("Device di-revoke: {} oleh: {}", device.getDeviceId(), revokedBy.getEmail());
    }

    @Transactional
    public void updateLastSeen(UUID deviceId) {
        deviceRepository.findById(deviceId).ifPresent(d -> {
            d.setLastSeenAt(OffsetDateTime.now());
            deviceRepository.save(d);
        });
    }
}
