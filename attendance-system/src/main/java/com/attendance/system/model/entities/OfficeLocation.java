package com.attendance.system.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "office_locations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OfficeLocation {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    /**
     * Radius maksimum (meter) agar absensi dianggap valid secara lokasi.
     */
    @Column(name = "radius_meters", nullable = false)
    @Builder.Default
    private Integer radiusMeters = 50;

    /**
     * Secret key TOTP base32, unik per kantor.
     * WAJIB dienkripsi di level aplikasi sebelum disimpan.
     */
    @Column(name = "totp_secret", nullable = false, length = 255)
    private String totpSecret;

    @Column(name = "totp_period", nullable = false)
    @Builder.Default
    private Integer totpPeriod = 30;

    @Column(name = "totp_digits", nullable = false)
    @Builder.Default
    private Integer totpDigits = 6;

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