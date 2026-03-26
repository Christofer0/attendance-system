package com.attendance.system.dto.response.attendance;

import com.attendance.system.model.enums.ScanType;
import com.attendance.system.model.enums.ValidationStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class AttendanceLogResponse {

    private UUID id;
    private UUID attendanceId;
    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private UUID officeLocationId;
    private String officeName;
    private UUID deviceId;
    private String deviceName;
    private String platform;
    private ScanType scanType;
    private OffsetDateTime scannedAt;
    private String tokenSubmitted;
    private BigDecimal scanLatitude;
    private BigDecimal scanLongitude;
    private BigDecimal distanceMeters;
    private ValidationStatus validationStatus;
    private String failureReason;
    private String ipAddress;
    private String userAgent;
    private OffsetDateTime createdAt;
}
