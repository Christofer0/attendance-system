package com.attendance.system.mapper;

import com.attendance.system.dto.response.schedule.WorkScheduleResponse;
import com.attendance.system.model.entities.WorkSchedule;
import org.springframework.stereotype.Component;

@Component
public class WorkScheduleMapper {

    public WorkScheduleResponse toResponse(WorkSchedule s) {
        return WorkScheduleResponse.builder()
                .id(s.getId())
                .companyId(s.getCompany().getId())
                .companyName(s.getCompany().getName())
                .name(s.getName())
                .checkInStart(s.getCheckInStart())
                .checkInEnd(s.getCheckInEnd())
                .workDurationHours(s.getWorkDurationHours())
                .breakDurationHours(s.getBreakDurationHours())
                .isDefault(s.getIsDefault())
                .isActive(s.getIsActive())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
