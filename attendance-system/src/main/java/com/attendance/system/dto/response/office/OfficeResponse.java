package com.attendance.system.dto.response.office;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class OfficeResponse {

    private UUID id;
    private UUID companyId;
    private String companyName;
    private String name;
    private String code;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer radiusMeters;
    private Integer totpPeriod;
    private Integer totpDigits;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}