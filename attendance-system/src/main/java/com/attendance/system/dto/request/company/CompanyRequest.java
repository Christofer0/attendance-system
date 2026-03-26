package com.attendance.system.dto.request.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompanyRequest {

    @NotBlank(message = "Nama perusahaan wajib diisi")
    @Size(max = 255)
    private String name;

    @NotBlank(message = "Slug wajib diisi")
    @Size(max = 100)
    private String slug;

    @Email(message = "Format email tidak valid")
    private String email;

    @Size(max = 30)
    private String phone;

    private String address;
    private String logoUrl;
}