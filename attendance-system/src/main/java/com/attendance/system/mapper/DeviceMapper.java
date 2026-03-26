package com.attendance.system.mapper;

import com.attendance.system.dto.response.device.DeviceResponse;
import com.attendance.system.model.entities.Device;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

    public DeviceResponse toResponse(Device d) {
        return DeviceResponse.builder()
                .id(d.getId())
                .employeeId(d.getEmployee().getId())
                .employeeFullName(d.getEmployee().getFullName())
                .deviceId(d.getDeviceId())
                .deviceName(d.getDeviceName())
                .platform(d.getPlatform())
                .osVersion(d.getOsVersion())
                .appVersion(d.getAppVersion())
                .status(d.getStatus())
                .registeredAt(d.getRegisteredAt())
                .lastSeenAt(d.getLastSeenAt())
                .revokedAt(d.getRevokedAt())
                .revokeReason(d.getRevokeReason())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
