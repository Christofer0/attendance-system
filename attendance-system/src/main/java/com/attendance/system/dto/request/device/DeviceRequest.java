package com.attendance.system.dto.request.device;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class DeviceRequest {

    @NotNull(message = "Employee ID wajib diisi")
    private UUID employeeId;

    @NotBlank(message = "Device ID wajib diisi")
    @Size(max = 255)
    private String deviceId;

    @Size(max = 255)
    private String deviceName;

    private String platform;

    @Size(max = 50)
    private String osVersion;

    @Size(max = 50)
    private String appVersion;

    private String fcmToken;
}
