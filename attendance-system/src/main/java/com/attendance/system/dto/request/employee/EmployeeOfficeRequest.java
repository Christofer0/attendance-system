package com.attendance.system.dto.request.employee;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class EmployeeOfficeRequest {

    @NotNull(message = "Office location ID wajib diisi")
    private UUID officeLocationId;

    private boolean isPrimary = false;
}
