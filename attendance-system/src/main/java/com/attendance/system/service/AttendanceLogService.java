package com.attendance.system.service;

import com.attendance.system.dto.response.attendance.AttendanceLogResponse;
import com.attendance.system.mapper.AttendanceLogMapper;
import com.attendance.system.model.enums.ValidationStatus;
import com.attendance.system.repository.AttendanceLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceLogService {

    private final AttendanceLogRepository attendanceLogRepository;
    private final AttendanceLogMapper     attendanceLogMapper;

    @Transactional(readOnly = true)
    public List<AttendanceLogResponse> findByAttendance(UUID attendanceId) {
        return attendanceLogRepository.findByAttendanceIdOrderByScannedAtAsc(attendanceId)
                .stream().map(attendanceLogMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceLogResponse> findByEmployee(UUID employeeId, OffsetDateTime from, OffsetDateTime to) {
        return attendanceLogRepository
                .findByEmployeeIdAndScannedAtBetweenOrderByScannedAtDesc(employeeId, from, to)
                .stream().map(attendanceLogMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<AttendanceLogResponse> findByCompanyAndStatus(UUID companyId, ValidationStatus status, Pageable pageable) {
        return attendanceLogRepository
                .findByEmployee_Company_IdAndValidationStatusOrderByScannedAtDesc(companyId, status, pageable)
                .map(attendanceLogMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<AttendanceLogResponse> findByOffice(UUID officeId, OffsetDateTime from, OffsetDateTime to) {
        return attendanceLogRepository.findByOfficeAndTimeRange(officeId, from, to)
                .stream().map(attendanceLogMapper::toResponse).toList();
    }
}
