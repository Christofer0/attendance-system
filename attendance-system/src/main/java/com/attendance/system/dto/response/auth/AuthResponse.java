package com.attendance.system.dto.response.auth;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

import com.attendance.system.model.enums.UserRole;

@Data
@Builder
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";

    private long expiresIn;   // detik

    // Info user yang login
    private UUID userId;
    private UUID employeeId;  // null jika super_admin
    private String email;
    private String fullName;
    private UserRole role;
    private UUID companyId;
    private String companyName;
}