package com.attendance.system.dto.response.employee;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class EmployeeOfficeResponse {

    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private UUID officeId;
    private String officeName;
    private String officeCode;
    private Boolean isPrimary;
    private OffsetDateTime assignedAt;
    private OffsetDateTime unassignedAt;
}
