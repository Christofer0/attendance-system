package com.attendance.system.service;

import com.attendance.system.dto.request.departement.DepartmentRequest;
import com.attendance.system.dto.response.departement.DepartmentResponse;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.DepartmentMapper;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.Department;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final CompanyRepository    companyRepository;
    private final DepartmentMapper     departmentMapper;

    // ── Find All by Company ───────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findByCompany(UUID companyId) {
        return departmentRepository.findByCompanyId(companyId)
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    // ── Find By Id ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DepartmentResponse findById(UUID id) {
        return departmentMapper.toResponse(getOrThrow(id));
    }

    // ── Create ────────────────────────────────────────────────────────────────

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company tidak ditemukan: " + request.getCompanyId()));

        if (request.getCode() != null
                && departmentRepository.existsByCompanyIdAndCode(
                        request.getCompanyId(), request.getCode())) {
            throw new ConflictException("Kode departemen sudah digunakan: " + request.getCode());
        }

        Department department = departmentMapper.toEntity(request, company);
        Department saved = departmentRepository.saveAndFlush(department);

        log.info("Department baru dibuat: {} | company: {}", saved.getName(), company.getSlug());
        return departmentMapper.toResponse(saved);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @Transactional
    public DepartmentResponse update(UUID id, DepartmentRequest request) {
        Department department = getOrThrow(id);

        if (request.getCode() != null
                && !request.getCode().equals(department.getCode())
                && departmentRepository.existsByCompanyIdAndCode(
                        department.getCompany().getId(), request.getCode())) {
            throw new ConflictException("Kode departemen sudah digunakan: " + request.getCode());
        }

        departmentMapper.updateEntity(department, request);
        Department saved = departmentRepository.saveAndFlush(department);

        log.info("Department diupdate: {}", saved.getName());
        return departmentMapper.toResponse(saved);
    }

    // ── Deactivate ────────────────────────────────────────────────────────────

    @Transactional
    public void deactivate(UUID id) {
        Department department = getOrThrow(id);
        department.setIsActive(false);
        departmentRepository.saveAndFlush(department);
        log.info("Department dinonaktifkan: {}", department.getName());
    }

    // ── Activate ──────────────────────────────────────────────────────────────

    @Transactional
    public void activate(UUID id) {
        Department department = getOrThrow(id);
        department.setIsActive(true);
        departmentRepository.saveAndFlush(department);
        log.info("Department diaktifkan: {}", department.getName());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Department getOrThrow(UUID id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department tidak ditemukan: " + id));
    }
}