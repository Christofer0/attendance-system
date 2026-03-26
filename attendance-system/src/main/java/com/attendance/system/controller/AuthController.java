package com.attendance.system.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import com.attendance.system.security.jwt.UserPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.attendance.system.dto.request.auth.ChangePasswordRequest;
import com.attendance.system.dto.request.auth.LoginRequest;
import com.attendance.system.dto.request.auth.RefreshTokenRequest;
import com.attendance.system.dto.request.auth.RegisterRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.auth.AuthResponse;
import com.attendance.system.model.enums.UserRole;
import com.attendance.system.service.AuthService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/v1/auth/login
     * Login dengan email + password + companySlug.
     * Tidak perlu token (public endpoint).
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        String clientIp = resolveClientIp(httpRequest);
        AuthResponse response = authService.login(request, clientIp);
        return ResponseEntity.ok(ApiResponse.ok("Login berhasil", response));
    }

    /**
     * POST /api/v1/auth/register
     * Registrasi karyawan baru. Hanya bisa dilakukan oleh admin.
     */
    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registrasi berhasil", response));
    }

    /**
     * POST /api/v1/auth/refresh
     * Tukar refresh token dengan access token baru.
     * Tidak perlu token (public endpoint).
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.ok("Token diperbarui", response));
    }

    /**
     * POST /api/v1/auth/logout
     * Logout — client wajib menghapus token dari storage lokal.
     * Membutuhkan access token yang valid.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7); // strip "Bearer "
        authService.logout(currentUser, token);
        return ResponseEntity.ok(ApiResponse.ok("Logout berhasil", null));
    }

    /**
     * POST /api/v1/auth/change-password
     * Ganti password user yang sedang login.
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody ChangePasswordRequest request) {

        authService.changePassword(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Password berhasil diubah", null));
    }

    /**
     * GET /api/v1/auth/me
     * Ambil informasi user yang sedang login dari token.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MeResponse>> me(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        MeResponse response = MeResponse.builder()
                .userId(currentUser.getId())
                .email(currentUser.getEmail())
                .role(currentUser.getRole())
                .companyId(currentUser.getCompanyId())
                .build();

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ── Inner DTO (hanya dipakai di endpoint /me) ─────────────────────────────

    @Data
    @Builder
    static class MeResponse {
        private java.util.UUID userId;
        private java.util.UUID companyId;
        private String email;
        private UserRole role;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * POST /api/v1/auth/users/{id}/reset-otp
     * Generate ulang OTP secret dan kirim QR code baru via email.
     * Hanya bisa dilakukan oleh ADMIN atau SUPER_ADMIN.
     */
    @PostMapping("/users/{id}/reset-otp")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetOtp(@PathVariable UUID id) {
        authService.resetOtp(id);
        return ResponseEntity.ok(ApiResponse.ok("OTP berhasil di-reset, QR code baru telah dikirim ke email", null));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}