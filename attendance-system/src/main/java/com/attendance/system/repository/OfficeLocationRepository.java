package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.OfficeLocation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfficeLocationRepository extends JpaRepository<OfficeLocation, UUID> {

    List<OfficeLocation> findByCompanyId(UUID companyId);

    List<OfficeLocation> findByCompanyIdAndIsActiveTrue(UUID companyId);

    Optional<OfficeLocation> findByIdAndIsActiveTrue(UUID id);

    boolean existsByCompanyIdAndCode(UUID companyId, String code);

    /**
     * Ambil semua kantor aktif beserta company-nya (eager fetch untuk menghindari N+1).
     */
    @Query("SELECT ol FROM OfficeLocation ol JOIN FETCH ol.company WHERE ol.company.id = :companyId AND ol.isActive = true")
    List<OfficeLocation> findActiveWithCompany(@Param("companyId") UUID companyId);
}