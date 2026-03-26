package com.attendance.system.dto.request.employee;

import com.attendance.system.model.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class EmployeeRequest {

    @NotNull(message = "Company ID wajib diisi")
    private UUID companyId;

    private UUID departmentId;

    private UUID workScheduleId;

    @NotBlank(message = "Nomor karyawan wajib diisi")
    @Size(max = 50)
    private String employeeNumber;

    @NotBlank(message = "Nama lengkap wajib diisi")
    @Size(max = 255)
    private String fullName;

    @Size(max = 255)
    private String position;

    @Size(max = 30)
    private String phone;

    private LocalDate joinDate;

    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotBlank(message = "Password wajib diisi")
    @Size(min = 8, message = "Password minimal 8 karakter")
    private String password;

    private UserRole role = UserRole.employee;
}
