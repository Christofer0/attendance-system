package com.attendance.system.service;

import com.attendance.system.dto.request.attendance.CheckInRequest;
import com.attendance.system.dto.request.attendance.CheckOutRequest;
import com.attendance.system.dto.response.attendance.AttendanceResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ForbiddenException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.exception.UnauthorizedException;
import com.attendance.system.mapper.AttendanceMapper;
import com.attendance.system.model.entities.*;
import com.attendance.system.model.enums.*;
import com.attendance.system.repository.*;
import com.attendance.system.util.TotpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository               attendanceRepository;
    private final AttendanceLogRepository            attendanceLogRepository;
    private final EmployeeRepository                 employeeRepository;
    private final OfficeLocationRepository           officeLocationRepository;
    private final DeviceRepository                   deviceRepository;
    private final EmployeeOfficeAssignmentRepository officeAssignmentRepository;
    private final WorkScheduleRepository             workScheduleRepository;
    private final AttendanceMapper                   attendanceMapper;
    private final TotpUtil                           totpUtil;
    private final DeviceService                      deviceService;

    // ── Queries ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AttendanceResponse> findByCompanyAndDate(UUID companyId, LocalDate date) {
        return attendanceRepository.findTodayByCompany(companyId, date)
                .stream().map(attendanceMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> findByEmployee(UUID employeeId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(employeeId, startDate, endDate)
                .stream().map(attendanceMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AttendanceResponse findById(UUID id) {
        return attendanceMapper.toResponse(
                attendanceRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Attendance tidak ditemukan")));
    }

    // ── Check In ──────────────────────────────────────────────────────────────

    @Transactional
    public AttendanceResponse checkIn(CheckInRequest req, HttpServletRequest http) {
        // STEP 1 — Device binding
        Device device = deviceRepository.findByDeviceIdAndStatus(req.getDeviceId(), DeviceStatus.active)
                .orElseThrow(() -> new UnauthorizedException("Perangkat tidak dikenali atau tidak aktif"));
        if (!device.getEmployee().getId().equals(req.getEmployeeId()))
            throw new ForbiddenException("Perangkat tidak terdaftar untuk akun ini");

        // STEP 2 — Employee & Office
        Employee employee = employeeRepository.findByIdAndIsActiveTrue(req.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan tidak ditemukan"));
        OfficeLocation office = officeLocationRepository.findByIdAndIsActiveTrue(req.getOfficeLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Kantor tidak ditemukan"));
        if (!officeAssignmentRepository.existsByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(
                employee.getId(), office.getId()))
            throw new ForbiddenException("Karyawan tidak terdaftar di kantor ini");

        // STEP 3 — TOTP
        if (!totpUtil.validateToken(office.getTotpSecret(), req.getToken(),
                office.getTotpPeriod(), office.getTotpDigits())) {
            saveLog(null, employee, office, device, ScanType.check_in, req.getToken(),
                    req.getScanLatitude(), req.getScanLongitude(), null,
                    ValidationStatus.failed_token, "Token QR tidak valid", http);
            throw new UnauthorizedException("Token QR tidak valid atau sudah kadaluarsa");
        }

        // STEP 4 — GPS
        double distance = haversine(
                office.getLatitude().doubleValue(), office.getLongitude().doubleValue(),
                req.getScanLatitude().doubleValue(), req.getScanLongitude().doubleValue());
        if (distance > office.getRadiusMeters()) {
            saveLog(null, employee, office, device, ScanType.check_in, req.getToken(),
                    req.getScanLatitude(), req.getScanLongitude(), distance,
                    ValidationStatus.failed_location,
                    "Lokasi di luar area kantor (" + Math.round(distance) + "m)", http);
            throw new BadRequestException(
                    "Lokasi kamu di luar area kantor (" + Math.round(distance) + "m dari kantor)");
        }

        // STEP 5 — Jadwal kerja
        WorkSchedule schedule = resolveSchedule(employee);
        LocalTime now = LocalTime.now();
        if (now.isBefore(schedule.getCheckInStart()) || now.isAfter(schedule.getCheckInEnd())) {
            saveLog(null, employee, office, device, ScanType.check_in, req.getToken(),
                    req.getScanLatitude(), req.getScanLongitude(), distance,
                    ValidationStatus.failed_schedule,
                    "Check-in di luar jam yang diizinkan", http);
            throw new BadRequestException("Check-in hanya bisa dilakukan antara "
                    + schedule.getCheckInStart() + " - " + schedule.getCheckInEnd());
        }

        // STEP 6 — Duplikat check-in
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), today)
                .orElse(null);
        if (attendance != null && attendance.getCheckInTime() != null)
            throw new BadRequestException("Sudah check-in hari ini");

        // STEP 7 — Simpan Attendance
        if (attendance == null) {
            attendance = Attendance.builder()
                    .employee(employee)
                    .officeLocation(office)
                    .attendanceDate(today)
                    .build();
        }
        attendance.setCheckInTime(OffsetDateTime.now());
        attendance.setStatus(AttendanceStatus.A);
        Attendance saved = attendanceRepository.saveAndFlush(attendance);

        // STEP 8 — Log
        saveLog(saved, employee, office, device, ScanType.check_in, req.getToken(),
                req.getScanLatitude(), req.getScanLongitude(), distance,
                ValidationStatus.success, null, http);

        // STEP 9 — lastSeen
        deviceService.updateLastSeen(device.getId());

        log.info("Check-in: {} | kantor: {}", employee.getFullName(), office.getName());
        return attendanceMapper.toResponse(saved);
    }

    // ── Check Out ─────────────────────────────────────────────────────────────

    @Transactional
    public AttendanceResponse checkOut(CheckOutRequest req, HttpServletRequest http) {
        // STEP 1 — Device binding
        Device device = deviceRepository.findByDeviceIdAndStatus(req.getDeviceId(), DeviceStatus.active)
                .orElseThrow(() -> new UnauthorizedException("Perangkat tidak dikenali atau tidak aktif"));
        if (!device.getEmployee().getId().equals(req.getEmployeeId()))
            throw new ForbiddenException("Perangkat tidak terdaftar untuk akun ini");

        // STEP 2 — Employee & Office
        Employee employee = employeeRepository.findByIdAndIsActiveTrue(req.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan tidak ditemukan"));
        OfficeLocation office = officeLocationRepository.findByIdAndIsActiveTrue(req.getOfficeLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Kantor tidak ditemukan"));
        if (!officeAssignmentRepository.existsByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(
                employee.getId(), office.getId()))
            throw new ForbiddenException("Karyawan tidak terdaftar di kantor ini");

        // STEP 3 — TOTP
        if (!totpUtil.validateToken(office.getTotpSecret(), req.getToken(),
                office.getTotpPeriod(), office.getTotpDigits())) {
            saveLog(null, employee, office, device, ScanType.check_out, req.getToken(),
                    req.getScanLatitude(), req.getScanLongitude(), null,
                    ValidationStatus.failed_token, "Token QR tidak valid", http);
            throw new UnauthorizedException("Token QR tidak valid atau sudah kadaluarsa");
        }

        // STEP 4 — GPS
        double distance = haversine(
                office.getLatitude().doubleValue(), office.getLongitude().doubleValue(),
                req.getScanLatitude().doubleValue(), req.getScanLongitude().doubleValue());
        if (distance > office.getRadiusMeters()) {
            saveLog(null, employee, office, device, ScanType.check_out, req.getToken(),
                    req.getScanLatitude(), req.getScanLongitude(), distance,
                    ValidationStatus.failed_location,
                    "Lokasi di luar area kantor (" + Math.round(distance) + "m)", http);
            throw new BadRequestException(
                    "Lokasi kamu di luar area kantor (" + Math.round(distance) + "m dari kantor)");
        }

        // STEP 5 — Cek attendance hari ini
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), LocalDate.now())
                .filter(a -> a.getCheckInTime() != null)
                .orElseThrow(() -> new BadRequestException("Belum check-in hari ini"));

        // STEP 6 — Hitung jam kerja & update status
        OffsetDateTime checkOut = OffsetDateTime.now();
        attendance.setCheckOutTime(checkOut);

        WorkSchedule schedule = resolveSchedule(employee);
        double workSeconds = java.time.Duration.between(attendance.getCheckInTime(), checkOut).getSeconds();
        double workHours   = (workSeconds / 3600.0) - schedule.getBreakDurationHours().doubleValue();
        workHours = Math.max(workHours, 0);
        BigDecimal totalWorkHours = BigDecimal.valueOf(workHours).setScale(2, RoundingMode.HALF_UP);
        attendance.setTotalWorkHours(totalWorkHours);

        AttendanceStatus currentStatus = attendance.getStatus();
        if (currentStatus != AttendanceStatus.S
                && currentStatus != AttendanceStatus.I
                && currentStatus != AttendanceStatus.C) {
            attendance.setStatus(
                    workHours >= schedule.getWorkDurationHours().doubleValue()
                            ? AttendanceStatus.V
                            : AttendanceStatus.A);
        }
        Attendance saved = attendanceRepository.saveAndFlush(attendance);

        // STEP 7 — Log
        saveLog(saved, employee, office, device, ScanType.check_out, req.getToken(),
                req.getScanLatitude(), req.getScanLongitude(), distance,
                ValidationStatus.success, null, http);

        // STEP 8 — lastSeen
        deviceService.updateLastSeen(device.getId());

        log.info("Check-out: {} | jam kerja: {}h", employee.getFullName(), totalWorkHours);
        return attendanceMapper.toResponse(saved);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private WorkSchedule resolveSchedule(Employee employee) {
        if (employee.getWorkSchedule() != null) return employee.getWorkSchedule();
        return workScheduleRepository
                .findByCompanyIdAndIsDefaultTrueAndIsActiveTrue(employee.getCompany().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jadwal kerja default tidak ditemukan untuk perusahaan ini"));
    }

    private void saveLog(Attendance attendance, Employee employee, OfficeLocation office,
                         Device device, ScanType scanType, String token,
                         BigDecimal lat, BigDecimal lon, Double distanceMeters,
                         ValidationStatus status, String failureReason,
                         HttpServletRequest http) {
        attendanceLogRepository.save(AttendanceLog.builder()
                .attendance(attendance)
                .employee(employee)
                .officeLocation(office)
                .device(device)
                .scanType(scanType)
                .tokenSubmitted(token)
                .scanLatitude(lat)
                .scanLongitude(lon)
                .distanceMeters(distanceMeters != null
                        ? BigDecimal.valueOf(distanceMeters).setScale(2, RoundingMode.HALF_UP)
                        : null)
                .validationStatus(status)
                .failureReason(failureReason)
                .ipAddress(resolveIp(http))
                .userAgent(http.getHeader("User-Agent"))
                .build());
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R    = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a    = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                    * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private String resolveIp(HttpServletRequest http) {
        String forwarded = http.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : http.getRemoteAddr();
    }
}
