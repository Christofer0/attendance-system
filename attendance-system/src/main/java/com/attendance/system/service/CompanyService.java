package com.attendance.system.service;

import com.attendance.system.dto.request.company.CompanyRequest;
import com.attendance.system.dto.response.company.CompanyResponse;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.CompanyMapper;
import com.attendance.system.model.entities.Company;
import com.attendance.system.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper     companyMapper;

    // ── Get Active (public, for login dropdown) ───────────────────────────────

    @Transactional(readOnly = true)
    public List<CompanyResponse> findAllActive() {
        return companyRepository.findAllByIsActiveTrue()
                .stream()
                .map(companyMapper::toResponse)
                .toList();
    }

    // ── Get All ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<CompanyResponse> findAll() {
        return companyRepository.findAll()
                .stream()
                .map(companyMapper::toResponse)
                .toList();
    }

    // ── Get By Id ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public CompanyResponse findById(UUID id) {
        return companyMapper.toResponse(getOrThrow(id));
    }

    // ── Create ────────────────────────────────────────────────────────────────

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        if (companyRepository.existsBySlug(request.getSlug())) {
            throw new ConflictException("Slug sudah digunakan: " + request.getSlug());
        }

        Company company = companyMapper.toEntity(request);
        companyRepository.saveAndFlush(company);

        log.info("Company baru dibuat: {}", company.getSlug());
        return companyMapper.toResponse(company);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @Transactional
    public CompanyResponse update(UUID id, CompanyRequest request) {
        Company company = getOrThrow(id);

        // Cek slug conflict hanya jika slug berubah
        if (!company.getSlug().equals(request.getSlug())
                && companyRepository.existsBySlug(request.getSlug())) {
            throw new ConflictException("Slug sudah digunakan: " + request.getSlug());
        }

        companyMapper.updateEntity(company, request);
        companyRepository.save(company);

        log.info("Company diupdate: {}", company.getSlug());
        return companyMapper.toResponse(company);
    }

    // ── Deactivate ────────────────────────────────────────────────────────────

    @Transactional
    public void deactivate(UUID id) {
        Company company = getOrThrow(id);
        company.setIsActive(false);
        companyRepository.save(company);
        log.info("Company dinonaktifkan: {}", company.getSlug());
    }

    // ── Activate ──────────────────────────────────────────────────────────────

    @Transactional
    public void activate(UUID id) {
        Company company = getOrThrow(id);
        company.setIsActive(true);
        companyRepository.save(company);
        log.info("Company diaktifkan: {}", company.getSlug());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Company getOrThrow(UUID id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company tidak ditemukan: " + id));
    }
}