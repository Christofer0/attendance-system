package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.Employee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByUserId(UUID userId);

    Optional<Employee> findByCompanyIdAndEmployeeNumber(UUID companyId, String employeeNumber);

    Optional<Employee> findByIdAndIsActiveTrue(UUID id);

    List<Employee> findByCompanyIdAndIsActiveTrue(UUID companyId);

    List<Employee> findByDepartmentIdAndIsActiveTrue(UUID departmentId);

    boolean existsByCompanyIdAndEmployeeNumber(UUID companyId, String employeeNumber);

    /**
     * Ambil employee beserta user, department, dan work schedule sekaligus.
     * Mencegah N+1 saat load detail karyawan.
     */
    @Query("""
            SELECT e FROM Employee e
            JOIN FETCH e.user
            LEFT JOIN FETCH e.department
            LEFT JOIN FETCH e.workSchedule
            WHERE e.id = :id AND e.isActive = true
            """)
    Optional<Employee> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Ambil semua karyawan aktif dalam satu perusahaan beserta department-nya.
     * Digunakan untuk halaman list karyawan di admin web.
     */
    @Query("""
            SELECT e FROM Employee e
            JOIN FETCH e.user u
            LEFT JOIN FETCH e.department d
            WHERE e.company.id = :companyId AND e.isActive = true
            ORDER BY e.fullName ASC
            """)
    List<Employee> findAllActiveWithDetails(@Param("companyId") UUID companyId);
}