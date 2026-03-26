package com.attendance.system.mapper;

import com.attendance.system.dto.request.office.OfficeRequest;
import com.attendance.system.dto.response.office.OfficeResponse;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.OfficeLocation;
import org.springframework.stereotype.Component;

@Component
public class OfficeMapper {

    public OfficeLocation toEntity(OfficeRequest request, Company company, String encryptedSecret) {
        return OfficeLocation.builder()
                .company(company)
                .name(request.getName())
                .code(request.getCode())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .radiusMeters(request.getRadiusMeters())
                .totpSecret(encryptedSecret)
                .isActive(true)
                .build();
    }

    public OfficeResponse toResponse(OfficeLocation office) {
        return OfficeResponse.builder()
                .id(office.getId())
                .companyId(office.getCompany().getId())
                .companyName(office.getCompany().getName())
                .name(office.getName())
                .code(office.getCode())
                .address(office.getAddress())
                .latitude(office.getLatitude())
                .longitude(office.getLongitude())
                .radiusMeters(office.getRadiusMeters())
                .totpPeriod(office.getTotpPeriod())
                .totpDigits(office.getTotpDigits())
                .isActive(office.getIsActive())
                .createdAt(office.getCreatedAt())
                .updatedAt(office.getUpdatedAt())
                .build();
    }

    public void updateEntity(OfficeLocation office, OfficeRequest request) {
        office.setName(request.getName());
        office.setCode(request.getCode());
        office.setAddress(request.getAddress());
        office.setLatitude(request.getLatitude());
        office.setLongitude(request.getLongitude());
        office.setRadiusMeters(request.getRadiusMeters());
    }
}