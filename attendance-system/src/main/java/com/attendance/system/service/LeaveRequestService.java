package com.attendance.system.service;

import com.attendance.system.dto.request.leave.LeaveRequestRequest;
import com.attendance.system.dto.response.leave.LeaveRequestResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ForbiddenException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.LeaveRequestMapper;
import com.attendance.system.model.entities.Attendance;
import com.attendance.system.model.entities.Employee;
import com.attendance.system.model.entities.LeaveRequest;
import com.attendance.system.model.entities.User;
import com.attendance.system.model.enums.AttendanceStatus;
import com.attendance.system.model.enums.LeaveStatus;
import com.attendance.system.repository.AttendanceRepository;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.repository.LeaveRequestRepository;
import com.attendance.system.repository.UserRepository;
import com.attendance.system.security.jwt.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository     employeeRepository;
    private final AttendanceRepository   attendanceRepository;
    private final UserRepository         userRepository;
    private final LeaveRequestMapper     leaveRequestMapper;

    @Transactional(readOnly = true)
    public Page<LeaveRequestResponse> findByEmployee(UUID employeeId, Pageable pageable) {
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId, pageable)
                .map(leaveRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> findPendingByCompany(UUID companyId) {
        return leaveRequestRepository.findPendingByCompany(companyId)
                .stream().map(leaveRequestMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<LeaveRequestResponse> findByCompanyAndStatus(UUID companyId, LeaveStatus status, Pageable pageable) {
        return leaveRequestRepository.findByCompanyAndStatus(companyId, status, pageable)
                .map(leaveRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public LeaveRequestResponse findById(UUID id) {
        return leaveRequestMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public LeaveRequestResponse create(LeaveRequestRequest request) {
        Employee employee = employeeRepository.findByIdAndIsActiveTrue(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan tidak ditemukan"));

        if (request.getStartDate().isBefore(LocalDate.now()))
            throw new BadRequestException("Tanggal mulai tidak boleh di masa lalu");

        if (request.getEndDate().isBefore(request.getStartDate()))
            throw new BadRequestException("Tanggal selesai tidak boleh sebelum tanggal mulai");

        if (!leaveRequestRepository.findOverlapping(
                employee.getId(), request.getStartDate(), request.getEndDate()).isEmpty())
            throw new ConflictException("Terdapat pengajuan yang bertabrakan pada tanggal "
                    + request.getStartDate() + " - " + request.getEndDate());

        attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
                        employee.getId(), request.getStartDate(), request.getEndDate())
                .stream()
                .filter(a -> a.getCheckInTime() != null
                        && a.getStatus() != AttendanceStatus.S
                        && a.getStatus() != AttendanceStatus.I
                        && a.getStatus() != AttendanceStatus.C)
                .findFirst()
                .ifPresent(a -> {
                    throw new ConflictException("Terdapat data absensi di tanggal "
                            + a.getAttendanceDate() + ", tidak bisa mengajukan izin");
                });

        LeaveRequest saved = leaveRequestRepository.saveAndFlush(LeaveRequest.builder()
                .employee(employee)
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .attachmentUrl(request.getAttachmentUrl())
                .build());

        log.info("Leave request dibuat: {} | employee: {} | {} - {}",
                saved.getId(), employee.getFullName(), saved.getStartDate(), saved.getEndDate());
        return leaveRequestMapper.toResponse(saved);
    }

    @Transactional
    public void cancel(UUID id, UUID employeeId) {
        LeaveRequest leave = getOrThrow(id);

        if (!leave.getEmployee().getId().equals(employeeId))
            throw new ForbiddenException("Anda tidak berhak membatalkan pengajuan ini");

        if (leave.getStatus() != LeaveStatus.pending)
            throw new BadRequestException("Hanya pengajuan berstatus pending yang bisa dibatalkan");

        leaveRequestRepository.delete(leave);
        log.info("Leave request dibatalkan: {} | employee: {}", id, employeeId);
    }

    @Transactional
    public LeaveRequestResponse approve(UUID id, UserPrincipal reviewer) {
        LeaveRequest leave = getOrThrow(id);

        if (leave.getStatus() != LeaveStatus.pending)
            throw new BadRequestException("Pengajuan sudah diproses sebelumnya");

        User reviewerUser = userRepository.findById(reviewer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        leave.setStatus(LeaveStatus.approved);
        leave.setReviewedBy(reviewerUser);
        leave.setReviewedAt(OffsetDateTime.now());
        LeaveRequest saved = leaveRequestRepository.saveAndFlush(leave);

        syncToAttendance(saved);

        log.info("Leave request approved: {} | reviewer: {}", id, reviewer.getEmail());
        return leaveRequestMapper.toResponse(saved);
    }

    @Transactional
    public LeaveRequestResponse reject(UUID id, UserPrincipal reviewer, String reviewNotes) {
        LeaveRequest leave = getOrThrow(id);

        if (leave.getStatus() != LeaveStatus.pending)
            throw new BadRequestException("Pengajuan sudah diproses sebelumnya");

        User reviewerUser = userRepository.findById(reviewer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        leave.setStatus(LeaveStatus.rejected);
        leave.setReviewedBy(reviewerUser);
        leave.setReviewedAt(OffsetDateTime.now());
        leave.setReviewNotes(reviewNotes);
        LeaveRequest saved = leaveRequestRepository.saveAndFlush(leave);

        log.info("Leave request rejected: {} | reviewer: {}", id, reviewer.getEmail());
        return leaveRequestMapper.toResponse(saved);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void syncToAttendance(LeaveRequest leave) {
        Employee employee = leave.getEmployee();
        AttendanceStatus attendanceStatus = AttendanceStatus.valueOf(leave.getLeaveType().name());
        long[] count = {0};

        leave.getStartDate().datesUntil(leave.getEndDate().plusDays(1)).forEach(date -> {
            Attendance attendance = attendanceRepository
                    .findByEmployeeIdAndAttendanceDate(employee.getId(), date)
                    .orElse(Attendance.builder()
                            .employee(employee)
                            .attendanceDate(date)
                            .build());
            attendance.setStatus(attendanceStatus);
            attendanceRepository.saveAndFlush(attendance);
            count[0]++;
        });

        log.info("Sync attendance untuk leave request: {} | {} tanggal diupdate", leave.getId(), count[0]);
    }

    private LeaveRequest getOrThrow(UUID id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request tidak ditemukan: " + id));
    }
}
