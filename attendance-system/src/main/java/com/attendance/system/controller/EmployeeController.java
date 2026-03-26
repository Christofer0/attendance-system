package com.attendance.system.controller;

import com.attendance.system.dto.request.employee.EmployeeOfficeRequest;
import com.attendance.system.dto.request.employee.EmployeeRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.employee.EmployeeOfficeResponse;
import com.attendance.system.dto.response.employee.EmployeeResponse;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.service.EmployeeService;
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
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> findByCompany(
            @RequestParam UUID companyId) {
        return ResponseEntity.ok(ApiResponse.ok(employeeService.findByCompany(companyId)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> me(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(employeeService.findMe(currentUser)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(employeeService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> create(
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Karyawan berhasil dibuat", employeeService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Karyawan berhasil diupdate", employeeService.update(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        employeeService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Karyawan dinonaktifkan", null));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable UUID id) {
        employeeService.activate(id);
        return ResponseEntity.ok(ApiResponse.ok("Karyawan diaktifkan", null));
    }

    // ── Office Assignments ────────────────────────────────────────────────────

    @GetMapping("/{id}/offices")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<EmployeeOfficeResponse>>> findOffices(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(employeeService.findOfficesByEmployee(id)));
    }

    @PostMapping("/{id}/offices")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeOfficeResponse>> assignOffice(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeOfficeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Kantor berhasil di-assign", employeeService.assignOffice(id, request)));
    }

    @DeleteMapping("/{id}/offices/{officeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unassignOffice(
            @PathVariable UUID id,
            @PathVariable UUID officeId) {
        employeeService.unassignOffice(id, officeId);
        return ResponseEntity.ok(ApiResponse.ok("Kantor berhasil di-unassign", null));
    }
}
