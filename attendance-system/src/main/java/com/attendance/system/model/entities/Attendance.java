package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.attendance.system.model.enums.AttendanceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "attendance",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "attendance_date"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Attendance {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_location_id")
    private OfficeLocation officeLocation;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "check_in_time")
    private OffsetDateTime checkInTime;

    /**
     * Selalu di-UPDATE ke waktu check-out terbaru (bukan insert baru).
     */
    @Column(name = "check_out_time")
    private OffsetDateTime checkOutTime;

    /**
     * Dihitung di application layer: (check_out - check_in) dikurangi
     * break_duration_hours, lalu disimpan di sini.
     */
    @Column(name = "total_work_hours", precision = 5, scale = 2)
    private BigDecimal totalWorkHours;

    /**
     * V=Valid(≥8jam), A=Alfa, S=Sakit, I=Izin, C=Cuti.
     * Dihitung ulang setiap ada perubahan.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false,
            columnDefinition = "attendance_status")
    @Builder.Default
    private AttendanceStatus status = AttendanceStatus.A;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}