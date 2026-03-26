package com.attendance.system.dto.response.report;

import com.attendance.system.model.enums.AttendanceStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class DailyAttendanceRow {

    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private String departmentName;
    private Map<LocalDate, AttendanceStatus> dailyStatus;
    private int totalV;
    private int totalA;
    private int totalS;
    private int totalI;
    private int totalC;
    private BigDecimal totalWorkHours;
}
