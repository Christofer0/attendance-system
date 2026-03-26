package com.attendance.system.dto.response.report;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class MonthlySummaryResponse {

    private UUID employeeId;
    private String employeeNumber;
    private String fullName;
    private String departmentName;
    private String month;
    private Integer totalV;
    private Integer totalA;
    private Integer totalS;
    private Integer totalI;
    private Integer totalC;
    private BigDecimal totalWorkHours;
}
