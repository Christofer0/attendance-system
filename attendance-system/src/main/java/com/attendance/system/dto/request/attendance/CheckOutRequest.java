package com.attendance.system.dto.request.attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CheckOutRequest {

    @NotNull(message = "Employee ID wajib diisi")
    private UUID employeeId;

    @NotNull(message = "Office location ID wajib diisi")
    private UUID officeLocationId;

    @NotBlank(message = "Token wajib diisi")
    private String token;

    @NotNull(message = "Latitude wajib diisi")
    private BigDecimal scanLatitude;

    @NotNull(message = "Longitude wajib diisi")
    private BigDecimal scanLongitude;

    @NotBlank(message = "Device ID wajib diisi")
    private String deviceId;
}
