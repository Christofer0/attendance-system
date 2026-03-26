package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "employee_office_assignments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "office_location_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeOfficeAssignment {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_location_id", nullable = false)
    private OfficeLocation officeLocation;

    /**
     * Kantor utama karyawan. Hanya boleh satu yang TRUE per karyawan pada satu waktu.
     * Enforcement dilakukan di application layer.
     */
    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "assigned_at", nullable = false)
    @Builder.Default
    private OffsetDateTime assignedAt = OffsetDateTime.now();

    /**
     * NULL berarti assignment masih aktif.
     */
    @Column(name = "unassigned_at")
    private OffsetDateTime unassignedAt;
}