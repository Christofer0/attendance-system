package com.attendance.system.mapper;

import com.attendance.system.dto.response.leave.LeaveRequestResponse;
import com.attendance.system.model.entities.LeaveRequest;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

@Component
public class LeaveRequestMapper {

    public LeaveRequestResponse toResponse(LeaveRequest l) {
        return LeaveRequestResponse.builder()
                .id(l.getId())
                .employeeId(l.getEmployee().getId())
                .employeeNumber(l.getEmployee().getEmployeeNumber())
                .fullName(l.getEmployee().getFullName())
                .departmentId(l.getEmployee().getDepartment() != null ? l.getEmployee().getDepartment().getId() : null)
                .departmentName(l.getEmployee().getDepartment() != null ? l.getEmployee().getDepartment().getName() : null)
                .leaveType(l.getLeaveType())
                .startDate(l.getStartDate())
                .endDate(l.getEndDate())
                .totalDays((int) ChronoUnit.DAYS.between(l.getStartDate(), l.getEndDate()) + 1)
                .reason(l.getReason())
                .attachmentUrl(l.getAttachmentUrl())
                .status(l.getStatus())
                .reviewedById(l.getReviewedBy() != null ? l.getReviewedBy().getId() : null)
                .reviewedByEmail(l.getReviewedBy() != null ? l.getReviewedBy().getEmail() : null)
                .reviewedAt(l.getReviewedAt())
                .reviewNotes(l.getReviewNotes())
                .createdAt(l.getCreatedAt())
                .updatedAt(l.getUpdatedAt())
                .build();
    }
}
