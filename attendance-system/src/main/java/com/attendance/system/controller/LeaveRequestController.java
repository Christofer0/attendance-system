package com.attendance.system.controller;

import com.attendance.system.dto.request.leave.LeaveRequestRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.leave.LeaveRequestResponse;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.model.enums.LeaveStatus;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final EmployeeRepository  employeeRepository;

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<Page<LeaveRequestResponse>>> me(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID employeeId = resolveEmployeeId(currentUser);
        return ResponseEntity.ok(ApiResponse.ok(leaveRequestService.findByEmployee(
                employeeId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Page<LeaveRequestResponse>>> byEmployee(
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(leaveRequestService.findByEmployee(
                employeeId, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveRequestResponse>>> pending(
            @RequestParam UUID companyId) {
        return ResponseEntity.ok(ApiResponse.ok(leaveRequestService.findPendingByCompany(companyId)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Page<LeaveRequestResponse>>> findAll(
            @RequestParam UUID companyId,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(leaveRequestService.findByCompanyAndStatus(
                companyId, status, PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(leaveRequestService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> create(
            @Valid @RequestBody LeaveRequestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Pengajuan berhasil dibuat", leaveRequestService.create(request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        leaveRequestService.cancel(id, resolveEmployeeId(currentUser));
        return ResponseEntity.ok(ApiResponse.ok("Pengajuan berhasil dibatalkan", null));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> approve(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok("Pengajuan disetujui", leaveRequestService.approve(id, currentUser)));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> reject(
            @PathVariable UUID id,
            @RequestParam(required = false) String reviewNotes,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok("Pengajuan ditolak", leaveRequestService.reject(id, currentUser, reviewNotes)));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private UUID resolveEmployeeId(UserPrincipal principal) {
        return employeeRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Data karyawan tidak ditemukan"))
                .getId();
    }
}
