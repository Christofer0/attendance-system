package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.Attendance;
import com.attendance.system.model.enums.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    /**
     * Cari rekap absensi karyawan pada tanggal tertentu.
     * Digunakan saat proses check-in / check-out.
     */
    Optional<Attendance> findByEmployeeIdAndAttendanceDate(UUID employeeId, LocalDate attendanceDate);

    /**
     * Rekap absensi karyawan dalam rentang tanggal (untuk laporan individu).
     */
    List<Attendance> findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
            UUID employeeId, LocalDate startDate, LocalDate endDate);

    /**
     * Semua absensi dalam rentang tanggal untuk satu perusahaan (dasar laporan bulanan).
     */
    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.employee e
            LEFT JOIN FETCH e.department
            WHERE e.company.id = :companyId
              AND a.attendanceDate BETWEEN :startDate AND :endDate
            ORDER BY e.fullName ASC, a.attendanceDate ASC
            """)
    List<Attendance> findByCompanyAndDateRange(
            @Param("companyId") UUID companyId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Absensi hari ini untuk semua karyawan di suatu perusahaan.
     * Digunakan oleh dashboard admin (v_today_attendance).
     */
    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.employee e
            JOIN FETCH e.user
            LEFT JOIN FETCH e.department
            WHERE e.company.id = :companyId
              AND a.attendanceDate = :date
            ORDER BY e.fullName ASC
            """)
    List<Attendance> findTodayByCompany(
            @Param("companyId") UUID companyId,
            @Param("date") LocalDate date);

    /**
     * Absensi hari ini untuk satu departemen.
     */
    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.employee e
            WHERE e.department.id = :departmentId
              AND a.attendanceDate = :date
            ORDER BY e.fullName ASC
            """)
    List<Attendance> findTodayByDepartment(
            @Param("departmentId") UUID departmentId,
            @Param("date") LocalDate date);

    /**
     * Hitung jumlah hari per status dalam satu bulan untuk satu karyawan.
     * Digunakan untuk rekap kolom total di laporan Excel.
     */
    @Query("""
            SELECT a.status, COUNT(a) FROM Attendance a
            WHERE a.employee.id = :employeeId
              AND a.attendanceDate BETWEEN :startDate AND :endDate
            GROUP BY a.status
            """)
    List<Object[]> countByStatusForEmployee(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Filter absensi berdasarkan status dalam rentang tanggal (misal: cari semua alfa).
     */
    List<Attendance> findByEmployee_Company_IdAndStatusAndAttendanceDateBetween(
            UUID companyId, AttendanceStatus status, LocalDate startDate, LocalDate endDate);
}