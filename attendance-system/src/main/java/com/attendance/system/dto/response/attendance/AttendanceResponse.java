package com.attendance.system.dto.response.attendance;

import com.attendance.system.model.enums.AttendanceStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class AttendanceResponse {

    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private UUID officeLocationId;
    private String officeName;
    private LocalDate attendanceDate;
    private OffsetDateTime checkInTime;
    private OffsetDateTime checkOutTime;
    private BigDecimal totalWorkHours;
    private AttendanceStatus status;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
