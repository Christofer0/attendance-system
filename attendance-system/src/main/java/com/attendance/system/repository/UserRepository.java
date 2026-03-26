package com.attendance.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.system.model.entities.User;
import com.attendance.system.model.enums.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByCompanyIdAndEmail(UUID companyId, String email);

    Optional<User> findByIdAndIsActiveTrue(UUID id);

    Optional<User> findByPasswordResetToken(String token);

    List<User> findByCompanyIdAndRole(UUID companyId, UserRole role);

    boolean existsByCompanyIdAndEmail(UUID companyId, String email);
}