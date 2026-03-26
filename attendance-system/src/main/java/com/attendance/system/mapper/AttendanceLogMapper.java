package com.attendance.system.mapper;

import com.attendance.system.dto.response.attendance.AttendanceLogResponse;
import com.attendance.system.model.entities.AttendanceLog;
import org.springframework.stereotype.Component;

@Component
public class AttendanceLogMapper {

    public AttendanceLogResponse toResponse(AttendanceLog l) {
        return AttendanceLogResponse.builder()
                .id(l.getId())
                .attendanceId(l.getAttendance() != null ? l.getAttendance().getId() : null)
                .employeeId(l.getEmployee().getId())
                .employeeNumber(l.getEmployee().getEmployeeNumber())
                .fullName(l.getEmployee().getFullName())
                .officeLocationId(l.getOfficeLocation() != null ? l.getOfficeLocation().getId() : null)
                .officeName(l.getOfficeLocation() != null ? l.getOfficeLocation().getName() : null)
                .deviceId(l.getDevice() != null ? l.getDevice().getId() : null)
                .deviceName(l.getDevice() != null ? l.getDevice().getDeviceName() : null)
                .platform(l.getDevice() != null ? l.getDevice().getPlatform() : null)
                .scanType(l.getScanType())
                .scannedAt(l.getScannedAt())
                .tokenSubmitted(l.getTokenSubmitted())
                .scanLatitude(l.getScanLatitude())
                .scanLongitude(l.getScanLongitude())
                .distanceMeters(l.getDistanceMeters())
                .validationStatus(l.getValidationStatus())
                .failureReason(l.getFailureReason())
                .ipAddress(l.getIpAddress())
                .userAgent(l.getUserAgent())
                .createdAt(l.getCreatedAt())
                .build();
    }
}
