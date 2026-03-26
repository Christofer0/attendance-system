package com.attendance.system.dto.response.leave;

import com.attendance.system.model.enums.LeaveStatus;
import com.attendance.system.model.enums.LeaveType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class LeaveRequestResponse {

    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private UUID departmentId;
    private String departmentName;
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalDays;
    private String reason;
    private String attachmentUrl;
    private LeaveStatus status;
    private UUID reviewedById;
    private String reviewedByEmail;
    private OffsetDateTime reviewedAt;
    private String reviewNotes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
