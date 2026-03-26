package com.attendance.system.dto.request.departement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.UUID;

@Data
public class DepartmentRequest {

    @NotNull(message = "Company ID wajib diisi")
    private UUID companyId;

    @NotBlank(message = "Nama departemen wajib diisi")
    @Size(max = 255)
    private String name;

    @Size(max = 50)
    private String code;

    private String description;
}