package com.attendance.system.controller;

import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.report.MonthlySummaryResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService      reportService;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<MonthlySummaryResponse>>> monthly(
            @RequestParam UUID companyId,
            @RequestParam int year,
            @RequestParam int month) {
        validateYearMonth(year, month);
        return ResponseEntity.ok(ApiResponse.ok(reportService.getMonthlySummary(companyId, year, month)));
    }

    @GetMapping("/monthly/export/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam UUID companyId,
            @RequestParam int year,
            @RequestParam int month) throws Exception {
        validateYearMonth(year, month);
        byte[] bytes = reportService.exportMonthlyExcel(companyId, year, month);
        String slug  = reportService.getCompanySlug(companyId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"absensi_" + slug + "_" + year + "_" + month + ".xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @GetMapping("/monthly/export/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam UUID companyId,
            @RequestParam int year,
            @RequestParam int month) {
        validateYearMonth(year, month);
        byte[] bytes = reportService.exportMonthlyCsv(companyId, year, month);
        String slug  = reportService.getCompanySlug(companyId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"absensi_" + slug + "_" + year + "_" + month + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }

    @GetMapping("/employee/{employeeId}/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<MonthlySummaryResponse>> employeeMonthly(
            @PathVariable UUID employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        validateYearMonth(year, month);
        return ResponseEntity.ok(ApiResponse.ok(reportService.getEmployeeMonthly(employeeId, year, month)));
    }

    @GetMapping("/me/monthly")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<MonthlySummaryResponse>> myMonthly(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam int year,
            @RequestParam int month) {
        validateYearMonth(year, month);
        UUID employeeId = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Data karyawan tidak ditemukan"))
                .getId();
        return ResponseEntity.ok(ApiResponse.ok(reportService.getEmployeeMonthly(employeeId, year, month)));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void validateYearMonth(int year, int month) {
        if (month < 1 || month > 12)
            throw new BadRequestException("Bulan tidak valid, gunakan angka 1-12");
        int currentYear = java.time.Year.now().getValue();
        if (year < 2020 || year > currentYear + 1)
            throw new BadRequestException("Tahun tidak valid");
    }
}
