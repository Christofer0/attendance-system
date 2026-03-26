package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "work_schedules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkSchedule {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Batas awal check-in. Default 08:00.
     */
    @Column(name = "check_in_start", nullable = false)
    @Builder.Default
    private LocalTime checkInStart = LocalTime.of(8, 0);

    /**
     * Batas akhir check-in agar tidak dianggap terlambat. Default 09:00.
     */
    @Column(name = "check_in_end", nullable = false)
    @Builder.Default
    private LocalTime checkInEnd = LocalTime.of(9, 0);

    /**
     * Jam kerja efektif. Default 8 jam.
     */
    @Column(name = "work_duration_hours", nullable = false, precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal workDurationHours = new BigDecimal("8.00");

    /**
     * Jam istirahat wajib. Default 1 jam.
     * Total durasi = work_duration_hours + break_duration_hours.
     */
    @Column(name = "break_duration_hours", nullable = false, precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal breakDurationHours = new BigDecimal("1.00");

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}