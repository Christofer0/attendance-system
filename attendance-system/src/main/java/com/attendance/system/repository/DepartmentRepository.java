package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.Department;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    List<Department> findByCompanyId(UUID companyId);

    List<Department> findByCompanyIdAndIsActiveTrue(UUID companyId);

    Optional<Department> findByCompanyIdAndCode(UUID companyId, String code);

    Optional<Department> findByIdAndIsActiveTrue(UUID id);

    boolean existsByCompanyIdAndCode(UUID companyId, String code);
}