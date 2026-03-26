package com.attendance.system.dto.request.office;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OfficeRequest {

    @NotNull(message = "Company ID wajib diisi")
    private UUID companyId;

    @NotBlank(message = "Nama kantor wajib diisi")
    @Size(max = 255)
    private String name;

    @Size(max = 50)
    private String code;

    private String address;

    @NotNull(message = "Latitude wajib diisi")
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private BigDecimal latitude;

    @NotNull(message = "Longitude wajib diisi")
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private BigDecimal longitude;

    @NotNull
    @Min(value = 10, message = "Radius minimal 10 meter")
    @Max(value = 5000, message = "Radius maksimal 5000 meter")
    private Integer radiusMeters = 50;
}