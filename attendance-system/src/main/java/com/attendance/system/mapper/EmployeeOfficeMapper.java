package com.attendance.system.mapper;

import com.attendance.system.dto.response.employee.EmployeeOfficeResponse;
import com.attendance.system.model.entities.EmployeeOfficeAssignment;
import org.springframework.stereotype.Component;

@Component
public class EmployeeOfficeMapper {

    public EmployeeOfficeResponse toResponse(EmployeeOfficeAssignment a) {
        return EmployeeOfficeResponse.builder()
                .id(a.getId())
                .employeeId(a.getEmployee().getId())
                .employeeNumber(a.getEmployee().getEmployeeNumber())
                .fullName(a.getEmployee().getFullName())
                .officeId(a.getOfficeLocation().getId())
                .officeName(a.getOfficeLocation().getName())
                .officeCode(a.getOfficeLocation().getCode())
                .isPrimary(a.getIsPrimary())
                .assignedAt(a.getAssignedAt())
                .unassignedAt(a.getUnassignedAt())
                .build();
    }
}
