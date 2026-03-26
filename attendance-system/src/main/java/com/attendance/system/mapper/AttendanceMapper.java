package com.attendance.system.mapper;

import com.attendance.system.dto.response.attendance.AttendanceResponse;
import com.attendance.system.model.entities.Attendance;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    public AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
                .id(a.getId())
                .employeeId(a.getEmployee().getId())
                .employeeNumber(a.getEmployee().getEmployeeNumber())
                .fullName(a.getEmployee().getFullName())
                .officeLocationId(a.getOfficeLocation() != null ? a.getOfficeLocation().getId() : null)
                .officeName(a.getOfficeLocation() != null ? a.getOfficeLocation().getName() : null)
                .attendanceDate(a.getAttendanceDate())
                .checkInTime(a.getCheckInTime())
                .checkOutTime(a.getCheckOutTime())
                .totalWorkHours(a.getTotalWorkHours())
                .status(a.getStatus())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
