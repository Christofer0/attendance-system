package com.attendance.system.dto.request.schedule;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class WorkScheduleRequest {

    @NotNull(message = "Company ID wajib diisi")
    private UUID companyId;

    @NotBlank(message = "Nama jadwal wajib diisi")
    private String name;

    @NotNull(message = "Batas awal check-in wajib diisi")
    private LocalTime checkInStart;

    @NotNull(message = "Batas akhir check-in wajib diisi")
    private LocalTime checkInEnd;

    @NotNull
    @DecimalMin(value = "1.0", message = "Jam kerja minimal 1 jam")
    private BigDecimal workDurationHours;

    @NotNull
    @DecimalMin(value = "0.0", message = "Jam istirahat tidak boleh negatif")
    private BigDecimal breakDurationHours;

    private Boolean isDefault = false;
}
