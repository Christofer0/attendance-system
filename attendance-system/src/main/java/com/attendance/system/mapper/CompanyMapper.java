package com.attendance.system.mapper;

import com.attendance.system.dto.request.company.CompanyRequest;
import com.attendance.system.dto.response.company.CompanyResponse;
import com.attendance.system.model.entities.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyMapper {

    public Company toEntity(CompanyRequest request) {
        return Company.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .logoUrl(request.getLogoUrl())
                .isActive(true)
                .build();
    }

    public CompanyResponse toResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .slug(company.getSlug())
                .email(company.getEmail())
                .phone(company.getPhone())
                .address(company.getAddress())
                .logoUrl(company.getLogoUrl())
                .isActive(company.getIsActive())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }

    public void updateEntity(Company company, CompanyRequest request) {
        company.setName(request.getName());
        company.setSlug(request.getSlug());
        company.setEmail(request.getEmail());
        company.setPhone(request.getPhone());
        company.setAddress(request.getAddress());
        company.setLogoUrl(request.getLogoUrl());
    }
}