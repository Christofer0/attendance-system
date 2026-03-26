package com.attendance.system.mapper;

import com.attendance.system.dto.response.employee.EmployeeResponse;
import com.attendance.system.model.entities.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee e) {
        return EmployeeResponse.builder()
                .id(e.getId())
                .userId(e.getUser().getId())
                .companyId(e.getCompany().getId())
                .companyName(e.getCompany().getName())
                .departmentId(e.getDepartment() != null ? e.getDepartment().getId() : null)
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .workScheduleId(e.getWorkSchedule() != null ? e.getWorkSchedule().getId() : null)
                .workScheduleName(e.getWorkSchedule() != null ? e.getWorkSchedule().getName() : null)
                .employeeNumber(e.getEmployeeNumber())
                .fullName(e.getFullName())
                .position(e.getPosition())
                .phone(e.getPhone())
                .joinDate(e.getJoinDate())
                .email(e.getUser().getEmail())
                .role(e.getUser().getRole())
                .isActive(e.getIsActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
