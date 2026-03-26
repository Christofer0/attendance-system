package com.attendance.system.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.LeaveRequest;
import com.attendance.system.model.enums.LeaveStatus;
import com.attendance.system.model.enums.LeaveType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

    /**
     * Riwayat pengajuan izin satu karyawan (terbaru di atas), dengan pagination.
     */
    Page<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId, Pageable pageable);

    /**
     * Semua pengajuan pending di satu perusahaan (antrian approval admin).
     */
    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            JOIN FETCH e.user
            LEFT JOIN FETCH e.department
            WHERE e.company.id = :companyId
              AND lr.status = 'pending'
            ORDER BY lr.createdAt ASC
            """)
    List<LeaveRequest> findPendingByCompany(@Param("companyId") UUID companyId);

    /**
     * Semua pengajuan di satu perusahaan dengan filter status, dengan pagination.
     */
    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            WHERE e.company.id = :companyId
              AND (:status IS NULL OR lr.status = :status)
            ORDER BY lr.createdAt DESC
            """)
    Page<LeaveRequest> findByCompanyAndStatus(
            @Param("companyId") UUID companyId,
            @Param("status") LeaveStatus status,
            Pageable pageable);

    /**
     * Cek apakah karyawan memiliki izin yang approved pada tanggal tertentu.
     * Digunakan saat fn_sync_leave_to_attendance equivalent di service layer.
     */
    @Query("""
            SELECT lr FROM LeaveRequest lr
            WHERE lr.employee.id = :employeeId
              AND lr.status = 'approved'
              AND :date BETWEEN lr.startDate AND lr.endDate
            """)
    List<LeaveRequest> findApprovedLeaveOnDate(
            @Param("employeeId") UUID employeeId,
            @Param("date") LocalDate date);

    /**
     * Cari pengajuan yang saling tumpang tindih tanggal untuk karyawan yang sama.
     * Digunakan untuk validasi sebelum menyimpan pengajuan baru.
     */
    @Query("""
            SELECT lr FROM LeaveRequest lr
            WHERE lr.employee.id = :employeeId
              AND lr.status != 'rejected'
              AND lr.startDate <= :endDate
              AND lr.endDate >= :startDate
            """)
    List<LeaveRequest> findOverlapping(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Rekap pengajuan berdasarkan tipe dan rentang tanggal (untuk laporan HR).
     */
    List<LeaveRequest> findByEmployee_Company_IdAndLeaveTypeAndStartDateBetween(
            UUID companyId, LeaveType leaveType, LocalDate startDate, LocalDate endDate);
}