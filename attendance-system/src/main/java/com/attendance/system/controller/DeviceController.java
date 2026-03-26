package com.attendance.system.controller;

import com.attendance.system.dto.request.device.DeviceRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.device.DeviceResponse;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<DeviceResponse>>> findByEmployee(
            @PathVariable UUID employeeId) {
        return ResponseEntity.ok(ApiResponse.ok(deviceService.findByEmployee(employeeId)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<DeviceResponse>> me(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(deviceService.findMyDevice(currentUser)));
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<DeviceResponse>> register(
            @Valid @RequestBody DeviceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Perangkat berhasil didaftarkan", deviceService.register(request)));
    }

    @PostMapping("/{id}/revoke")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> revoke(
            @PathVariable UUID id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        deviceService.revoke(id, currentUser.getId(), reason);
        return ResponseEntity.ok(ApiResponse.ok("Perangkat berhasil di-revoke", null));
    }
}
