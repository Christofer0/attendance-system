package com.attendance.system.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.AttendanceLog;
import com.attendance.system.model.enums.ScanType;
import com.attendance.system.model.enums.ValidationStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, UUID> {

    /**
     * Semua log untuk satu rekap absensi tertentu.
     */
    List<AttendanceLog> findByAttendanceIdOrderByScannedAtAsc(UUID attendanceId);

    /**
     * Riwayat scan karyawan dalam rentang waktu (untuk audit trail).
     */
    List<AttendanceLog> findByEmployeeIdAndScannedAtBetweenOrderByScannedAtDesc(
            UUID employeeId, OffsetDateTime from, OffsetDateTime to);

    /**
     * Ambil log terakhir milik karyawan berdasarkan tipe scan.
     * Contoh: cek apakah sudah check-in hari ini.
     */
    Optional<AttendanceLog> findTopByEmployeeIdAndScanTypeOrderByScannedAtDesc(
            UUID employeeId, ScanType scanType);

    /**
     * Log yang gagal validasi (untuk investigasi keamanan).
     */
    Page<AttendanceLog> findByEmployee_Company_IdAndValidationStatusOrderByScannedAtDesc(
            UUID companyId, ValidationStatus validationStatus, Pageable pageable);

    /**
     * Semua log scan di satu kantor dalam rentang waktu (untuk audit kantor).
     */
    @Query("""
            SELECT al FROM AttendanceLog al
            JOIN FETCH al.employee e
            WHERE al.officeLocation.id = :officeId
              AND al.scannedAt BETWEEN :from AND :to
            ORDER BY al.scannedAt DESC
            """)
    List<AttendanceLog> findByOfficeAndTimeRange(
            @Param("officeId") UUID officeId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);

    /**
     * Hitung total scan gagal per device dalam 1 jam terakhir.
     * Digunakan untuk rate-limiting / deteksi brute-force.
     */
    @Query("""
            SELECT COUNT(al) FROM AttendanceLog al
            WHERE al.device.id = :deviceId
              AND al.validationStatus != 'success'
              AND al.scannedAt >= :since
            """)
    long countRecentFailuresByDevice(
            @Param("deviceId") UUID deviceId,
            @Param("since") OffsetDateTime since);
}