package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import com.attendance.system.model.enums.DeviceStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Device binding per karyawan.
 * Hanya satu device berstatus 'active' per employee.
 * Riwayat perangkat lama tetap tersimpan dengan status 'revoked'.
 */
@Entity
@Table(name = "devices")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Device {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Unique ID dari perangkat (ANDROID_ID / IDFV).
     */
    @Column(name = "device_id", nullable = false, length = 255)
    private String deviceId;

    @Column(name = "device_name", length = 255)
    private String deviceName;

    /**
     * 'android' | 'ios'
     */
    @Column(name = "platform", length = 50)
    private String platform;

    @Column(name = "os_version", length = 50)
    private String osVersion;

    @Column(name = "app_version", length = 50)
    private String appVersion;

    /**
     * Token FCM untuk push notification (opsional).
     */
    @Column(name = "fcm_token", columnDefinition = "TEXT")
    private String fcmToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false,
            columnDefinition = "device_status")
    @Builder.Default
    private DeviceStatus status = DeviceStatus.active;

    @Column(name = "revoked_at")
    private OffsetDateTime revokedAt;

    /**
     * NULL = karyawan sendiri yang reset; diisi UUID = admin yang merevoke.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revoked_by")
    private User revokedBy;

    @Column(name = "revoke_reason", columnDefinition = "TEXT")
    private String revokeReason;

    @Column(name = "registered_at", nullable = false)
    @Builder.Default
    private OffsetDateTime registeredAt = OffsetDateTime.now();

    @Column(name = "last_seen_at")
    private OffsetDateTime lastSeenAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}