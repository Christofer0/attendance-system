package com.attendance.system.dto.response.schedule;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class WorkScheduleResponse {

    private UUID id;
    private UUID companyId;
    private String companyName;
    private String name;
    private LocalTime checkInStart;
    private LocalTime checkInEnd;
    private BigDecimal workDurationHours;
    private BigDecimal breakDurationHours;
    private Boolean isDefault;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
