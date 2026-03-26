package com.attendance.system.dto.request.leave;

import com.attendance.system.model.enums.LeaveType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class LeaveRequestRequest {

    @NotNull(message = "Employee ID wajib diisi")
    private UUID employeeId;

    @NotNull(message = "Tipe izin wajib diisi")
    private LeaveType leaveType;

    @NotNull(message = "Tanggal mulai wajib diisi")
    private LocalDate startDate;

    @NotNull(message = "Tanggal selesai wajib diisi")
    private LocalDate endDate;

    private String reason;
    private String attachmentUrl;
}
