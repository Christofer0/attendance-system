package com.attendance.system.dto.request.auth;

import com.attendance.system.model.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    private String companySlug;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @NotBlank
    private String fullName;

    private String employeeNumber; // auto-generated jika null

    private String position;
    private String phone;

    // Opsional — jika null akan pakai department & schedule default
    private java.util.UUID departmentId;
    private java.util.UUID workScheduleId;

    // Role selalu employee untuk self-register
    private UserRole role = UserRole.employee;
}