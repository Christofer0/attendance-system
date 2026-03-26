package com.attendance.system.dto.response.departement;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class DepartmentResponse {

    private UUID id;
    private UUID companyId;
    private String companyName;
    private String name;
    private String code;
    private String description;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}