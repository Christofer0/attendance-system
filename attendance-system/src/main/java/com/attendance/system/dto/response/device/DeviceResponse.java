package com.attendance.system.dto.response.device;

import com.attendance.system.model.enums.DeviceStatus;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class DeviceResponse {

    private UUID id;
    private UUID employeeId;
    private String employeeFullName;
    private String deviceId;
    private String deviceName;
    private String platform;
    private String osVersion;
    private String appVersion;
    private DeviceStatus status;
    private OffsetDateTime registeredAt;
    private OffsetDateTime lastSeenAt;
    private OffsetDateTime revokedAt;
    private String revokeReason;
    private OffsetDateTime createdAt;
}
