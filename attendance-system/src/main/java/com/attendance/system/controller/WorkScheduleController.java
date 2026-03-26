package com.attendance.system.controller;

import com.attendance.system.dto.request.schedule.WorkScheduleRequest;
import com.attendance.system.dto.response.ApiResponse;
import com.attendance.system.dto.response.schedule.WorkScheduleResponse;
import com.attendance.system.service.WorkScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/work-schedules")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkScheduleResponse>>> findByCompany(
            @RequestParam UUID companyId) {
        return ResponseEntity.ok(ApiResponse.ok(workScheduleService.findByCompany(companyId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkScheduleResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(workScheduleService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkScheduleResponse>> create(
            @Valid @RequestBody WorkScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Jadwal kerja berhasil dibuat", workScheduleService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkScheduleResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody WorkScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Jadwal kerja berhasil diupdate", workScheduleService.update(id, request)));
    }

    @PatchMapping("/{id}/set-default")
    public ResponseEntity<ApiResponse<Void>> setDefault(@PathVariable UUID id) {
        workScheduleService.setDefault(id);
        return ResponseEntity.ok(ApiResponse.ok("Jadwal kerja dijadikan default", null));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        workScheduleService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Jadwal kerja dinonaktifkan", null));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable UUID id) {
        workScheduleService.activate(id);
        return ResponseEntity.ok(ApiResponse.ok("Jadwal kerja diaktifkan", null));
    }
}
