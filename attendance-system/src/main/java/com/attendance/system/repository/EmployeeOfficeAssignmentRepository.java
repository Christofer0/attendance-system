package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.EmployeeOfficeAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeOfficeAssignmentRepository extends JpaRepository<EmployeeOfficeAssignment, UUID> {

    /**
     * Ambil semua kantor yang masih aktif (unassigned_at = NULL) untuk satu karyawan.
     */
    List<EmployeeOfficeAssignment> findByEmployeeIdAndUnassignedAtIsNull(UUID employeeId);

    /**
     * Ambil kantor utama (primary) karyawan yang masih aktif.
     */
    Optional<EmployeeOfficeAssignment> findByEmployeeIdAndIsPrimaryTrueAndUnassignedAtIsNull(UUID employeeId);

    /**
     * Cek apakah karyawan terdaftar di kantor tertentu dan masih aktif.
     */
    Optional<EmployeeOfficeAssignment> findByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(
            UUID employeeId, UUID officeLocationId);

    boolean existsByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(UUID employeeId, UUID officeLocationId);

    /**
     * Ambil semua karyawan aktif di satu kantor beserta data employee-nya.
     */
    @Query("""
            SELECT eoa FROM EmployeeOfficeAssignment eoa
            JOIN FETCH eoa.employee e
            JOIN FETCH e.user
            WHERE eoa.officeLocation.id = :officeId
              AND eoa.unassignedAt IS NULL
              AND e.isActive = true
            ORDER BY e.fullName ASC
            """)
    List<EmployeeOfficeAssignment> findActiveEmployeesByOffice(@Param("officeId") UUID officeId);
}