package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.WorkSchedule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    List<WorkSchedule> findByCompanyId(UUID companyId);

    List<WorkSchedule> findByCompanyIdAndIsActiveTrue(UUID companyId);

    /**
     * Ambil jadwal kerja default untuk suatu perusahaan.
     * Digunakan sebagai fallback jika employee.work_schedule_id = NULL.
     */
    Optional<WorkSchedule> findByCompanyIdAndIsDefaultTrueAndIsActiveTrue(UUID companyId);

    Optional<WorkSchedule> findByIdAndIsActiveTrue(UUID id);
}