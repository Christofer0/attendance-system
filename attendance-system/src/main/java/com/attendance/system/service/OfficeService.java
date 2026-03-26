package com.attendance.system.service;

import com.attendance.system.dto.request.office.OfficeRequest;
import com.attendance.system.dto.response.office.OfficeResponse;
import com.attendance.system.dto.response.office.QrResponse;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.OfficeMapper;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.OfficeLocation;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.repository.OfficeLocationRepository;
import com.attendance.system.util.TotpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfficeService {

    private final OfficeLocationRepository officeRepository;
    private final CompanyRepository        companyRepository;
    private final OfficeMapper             officeMapper;
    private final TotpUtil                 totpUtil;

    /*
     * Catatan: totpSecret disimpan as-is di sini (plaintext base32).
     * Jika ingin enkripsi AES-256, inject EncryptionUtil dan wrap
     * totpUtil.generateSecret() → encryptionUtil.encrypt(secret)
     * sebelum disimpan, lalu decrypt saat generate QR.
     */

    // ── Get All by Company ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<OfficeResponse> findByCompany(UUID companyId) {
        return officeRepository.findByCompanyId(companyId)
                .stream()
                .map(officeMapper::toResponse)
                .toList();
    }

    // ── Get By Id ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public OfficeResponse findById(UUID id) {
        return officeMapper.toResponse(getOrThrow(id));
    }

    // ── Create ────────────────────────────────────────────────────────────────

    @Transactional
    public OfficeResponse create(OfficeRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company tidak ditemukan: " + request.getCompanyId()));

        if (request.getCode() != null
                && officeRepository.existsByCompanyIdAndCode(
                        request.getCompanyId(), request.getCode())) {
            throw new ConflictException("Kode kantor sudah digunakan: " + request.getCode());
        }

        // Generate TOTP secret unik per kantor
        String secret = totpUtil.generateSecret();

        OfficeLocation office = officeMapper.toEntity(request, company, secret);
        officeRepository.saveAndFlush(office);

        log.info("Office baru dibuat: {} | company: {}", office.getName(), company.getSlug());
        return officeMapper.toResponse(office);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @Transactional
    public OfficeResponse update(UUID id, OfficeRequest request) {
        OfficeLocation office = getOrThrow(id);

        if (request.getCode() != null
                && !request.getCode().equals(office.getCode())
                && officeRepository.existsByCompanyIdAndCode(
                        office.getCompany().getId(), request.getCode())) {
            throw new ConflictException("Kode kantor sudah digunakan: " + request.getCode());
        }

        officeMapper.updateEntity(office, request);
        officeRepository.save(office);

        log.info("Office diupdate: {}", office.getName());
        return officeMapper.toResponse(office);
    }

    // ── Deactivate / Activate ─────────────────────────────────────────────────

    @Transactional
    public void deactivate(UUID id) {
        OfficeLocation office = getOrThrow(id);
        office.setIsActive(false);
        officeRepository.save(office);
        log.info("Office dinonaktifkan: {}", office.getName());
    }

    @Transactional
    public void activate(UUID id) {
        OfficeLocation office = getOrThrow(id);
        office.setIsActive(true);
        officeRepository.save(office);
        log.info("Office diaktifkan: {}", office.getName());
    }

    // ── Generate QR Token ─────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public QrResponse generateQr(UUID id) {
        OfficeLocation office = getOrThrow(id);

        String token = totpUtil.generateToken(
                office.getTotpSecret(),
                office.getTotpPeriod(),
                office.getTotpDigits()
        );

        return QrResponse.builder()
                .officeId(office.getId())
                .officeName(office.getName())
                .token(token)
                .remainingSeconds(totpUtil.remainingSeconds(office.getTotpPeriod()))
                .period(office.getTotpPeriod())
                .build();
    }

    // ── Regenerate Secret ─────────────────────────────────────────────────────

    @Transactional
    public void regenerateSecret(UUID id) {
        OfficeLocation office = getOrThrow(id);
        office.setTotpSecret(totpUtil.generateSecret());
        officeRepository.save(office);
        log.info("TOTP secret di-regenerate untuk office: {}", office.getName());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private OfficeLocation getOrThrow(UUID id) {
        return officeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Office tidak ditemukan: " + id));
    }
}