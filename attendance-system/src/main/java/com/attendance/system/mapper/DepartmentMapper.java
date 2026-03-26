package com.attendance.system.mapper;

import com.attendance.system.dto.request.departement.DepartmentRequest;
import com.attendance.system.dto.response.departement.DepartmentResponse;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    public Department toEntity(DepartmentRequest request, Company company) {
        return Department.builder()
                .company(company)
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .isActive(true)
                .build();
    }

    public DepartmentResponse toResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .companyId(department.getCompany().getId())
                .companyName(department.getCompany().getName())
                .name(department.getName())
                .code(department.getCode())
                .description(department.getDescription())
                .isActive(department.getIsActive())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }

    public void updateEntity(Department department, DepartmentRequest request) {
        department.setName(request.getName());
        department.setCode(request.getCode());
        department.setDescription(request.getDescription());
    }
}