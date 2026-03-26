package com.attendance.system.controller;

import com.attendance.system.dto.request.office.OfficeRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.office.OfficeResponse;
import com.attendance.system.dto.response.office.QrResponse;
import com.attendance.system.service.OfficeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/offices")
@RequiredArgsConstructor
public class OfficeController {

    private final OfficeService officeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<OfficeResponse>>> findByCompany(
            @RequestParam UUID companyId) {
        return ResponseEntity.ok(ApiResponse.ok(officeService.findByCompany(companyId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<OfficeResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(officeService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<OfficeResponse>> create(
            @Valid @RequestBody OfficeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Office berhasil dibuat", officeService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<OfficeResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody OfficeRequest request) {
        return ResponseEntity.ok(
                ApiResponse.ok("Office berhasil diupdate", officeService.update(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        officeService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Office dinonaktifkan", null));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable UUID id) {
        officeService.activate(id);
        return ResponseEntity.ok(ApiResponse.ok("Office diaktifkan", null));
    }

    /**
     * GET /api/v1/offices/{id}/qr
     * Generate token TOTP saat ini untuk ditampilkan di monitor kantor.
     * Bisa diakses EMPLOYEE (untuk keperluan display di layar kantor).
     */
    @GetMapping("/{id}/qr")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<QrResponse>> generateQr(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(officeService.generateQr(id)));
    }

    /**
     * POST /api/v1/offices/{id}/regenerate-secret
     * Reset TOTP secret — semua QR Code lama langsung tidak valid.
     * Gunakan hanya jika secret bocor.
     */
    @PostMapping("/{id}/regenerate-secret")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> regenerateSecret(@PathVariable UUID id) {
        officeService.regenerateSecret(id);
        return ResponseEntity.ok(ApiResponse.ok("TOTP secret berhasil di-regenerate", null));
    }
}