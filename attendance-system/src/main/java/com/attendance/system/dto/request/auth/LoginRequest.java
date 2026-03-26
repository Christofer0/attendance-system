package com.attendance.system.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotBlank(message = "Password wajib diisi")
    private String password;

    @NotBlank(message = "Company slug wajib diisi")
    private String companySlug;

    @Pattern(regexp = "\\d{6}", message = "OTP harus 6 digit angka")
    private String otp;
}
