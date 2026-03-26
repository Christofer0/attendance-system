package com.attendance.system.controller;

import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.attendance.AttendanceLogResponse;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.model.enums.ValidationStatus;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.service.AttendanceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance-logs")
@RequiredArgsConstructor
public class AttendanceLogController {

    private final AttendanceLogService attendanceLogService;
    private final EmployeeRepository   employeeRepository;

    @GetMapping("/attendance/{attendanceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<AttendanceLogResponse>>> byAttendance(
            @PathVariable UUID attendanceId) {
        return ResponseEntity.ok(ApiResponse.ok(attendanceLogService.findByAttendance(attendanceId)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<AttendanceLogResponse>>> byEmployee(
            @PathVariable UUID employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceLogService.findByEmployee(employeeId, defaultFrom(from), defaultTo(to))));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<AttendanceLogResponse>>> me(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to) {
        UUID employeeId = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Data karyawan tidak ditemukan"))
                .getId();
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceLogService.findByEmployee(employeeId, defaultFrom(from), defaultTo(to))));
    }

    @GetMapping("/failed")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Page<AttendanceLogResponse>>> failed(
            @RequestParam UUID companyId,
            @RequestParam(defaultValue = "failed_token") ValidationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AttendanceLogResponse> result = attendanceLogService.findByCompanyAndStatus(
                companyId, status, PageRequest.of(page, size, Sort.by("scannedAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/office/{officeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<AttendanceLogResponse>>> byOffice(
            @PathVariable UUID officeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceLogService.findByOffice(officeId, defaultFrom(from), defaultTo(to))));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private OffsetDateTime defaultFrom(OffsetDateTime from) {
        return from != null ? from : YearMonth.now().atDay(1).atStartOfDay().atOffset(OffsetDateTime.now().getOffset());
    }

    private OffsetDateTime defaultTo(OffsetDateTime to) {
        return to != null ? to : OffsetDateTime.now();
    }
}
