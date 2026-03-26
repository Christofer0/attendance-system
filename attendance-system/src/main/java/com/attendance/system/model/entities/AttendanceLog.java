package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.UuidGenerator;

import com.attendance.system.model.enums.ScanType;
import com.attendance.system.model.enums.ValidationStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Audit log setiap scan QR Code.
 * Append-only — tidak boleh diupdate/delete.
 */
@Entity
@Table(name = "attendance_logs")
@Immutable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceLog {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attendance_id")
    private Attendance attendance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_location_id")
    private OfficeLocation officeLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private Device device;

    @Enumerated(EnumType.STRING)
    @Column(name = "scan_type", nullable = false,
            columnDefinition = "scan_type")
    private ScanType scanType;

    @Column(name = "scanned_at", nullable = false)
    @Builder.Default
    private OffsetDateTime scannedAt = OffsetDateTime.now();

    /**
     * Token TOTP yang dikirim device.
     * Disimpan untuk audit, bukan untuk re-validasi.
     */
    @Column(name = "token_submitted", nullable = false, length = 20)
    private String tokenSubmitted;

    @Column(name = "scan_latitude", precision = 10, scale = 7)
    private BigDecimal scanLatitude;

    @Column(name = "scan_longitude", precision = 10, scale = 7)
    private BigDecimal scanLongitude;

    /**
     * Jarak antara GPS karyawan dan koordinat kantor,
     * dihitung server dengan Haversine formula (meter).
     */
    @Column(name = "distance_meters", precision = 8, scale = 2)
    private BigDecimal distanceMeters;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status", nullable = false,
            columnDefinition = "validation_status")
    private ValidationStatus validationStatus;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "ip_address", columnDefinition = "INET")
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();
}