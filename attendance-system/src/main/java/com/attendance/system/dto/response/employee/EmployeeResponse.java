package com.attendance.system.dto.response.employee;

import com.attendance.system.model.enums.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class EmployeeResponse {

    private UUID id;
    private UUID userId;
    private UUID companyId;
    private String companyName;
    private UUID departmentId;
    private String departmentName;
    private UUID workScheduleId;
    private String workScheduleName;
    private String employeeNumber;
    private String fullName;
    private String position;
    private String phone;
    private LocalDate joinDate;
    private String email;
    private UserRole role;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
