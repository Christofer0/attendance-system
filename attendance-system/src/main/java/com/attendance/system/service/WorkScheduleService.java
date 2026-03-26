package com.attendance.system.service;

import com.attendance.system.dto.request.schedule.WorkScheduleRequest;
import com.attendance.system.dto.response.schedule.WorkScheduleResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.WorkSchedule;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.mapper.WorkScheduleMapper;
import com.attendance.system.repository.WorkScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final CompanyRepository      companyRepository;
    private final WorkScheduleMapper     workScheduleMapper;

    @Transactional(readOnly = true)
    public List<WorkScheduleResponse> findByCompany(UUID companyId) {
        return workScheduleRepository.findByCompanyId(companyId)
                .stream().map(workScheduleMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WorkScheduleResponse findById(UUID id) {
        return workScheduleMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public WorkScheduleResponse create(WorkScheduleRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company tidak ditemukan: " + request.getCompanyId()));

        // Jika jadwal baru dijadikan default, unset default yang lama
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetCurrentDefault(request.getCompanyId());
        }

        WorkSchedule saved = workScheduleRepository.saveAndFlush(
                WorkSchedule.builder()
                        .company(company)
                        .name(request.getName())
                        .checkInStart(request.getCheckInStart())
                        .checkInEnd(request.getCheckInEnd())
                        .workDurationHours(request.getWorkDurationHours())
                        .breakDurationHours(request.getBreakDurationHours())
                        .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                        .build());

        log.info("WorkSchedule dibuat: {} | company: {}", saved.getName(), company.getSlug());
        return workScheduleMapper.toResponse(saved);
    }

    @Transactional
    public WorkScheduleResponse update(UUID id, WorkScheduleRequest request) {
        WorkSchedule schedule = getOrThrow(id);

        if (Boolean.TRUE.equals(request.getIsDefault()) && !Boolean.TRUE.equals(schedule.getIsDefault())) {
            unsetCurrentDefault(schedule.getCompany().getId());
        }

        schedule.setName(request.getName());
        schedule.setCheckInStart(request.getCheckInStart());
        schedule.setCheckInEnd(request.getCheckInEnd());
        schedule.setWorkDurationHours(request.getWorkDurationHours());
        schedule.setBreakDurationHours(request.getBreakDurationHours());
        schedule.setIsDefault(Boolean.TRUE.equals(request.getIsDefault()));

        log.info("WorkSchedule diupdate: {}", schedule.getName());
        return workScheduleMapper.toResponse(workScheduleRepository.saveAndFlush(schedule));
    }

    @Transactional
    public void setDefault(UUID id) {
        WorkSchedule schedule = getOrThrow(id);
        if (!Boolean.TRUE.equals(schedule.getIsActive()))
            throw new BadRequestException("Jadwal tidak aktif, tidak bisa dijadikan default");

        unsetCurrentDefault(schedule.getCompany().getId());
        schedule.setIsDefault(true);
        workScheduleRepository.save(schedule);
        log.info("WorkSchedule default diset: {}", schedule.getName());
    }

    @Transactional
    public void deactivate(UUID id) {
        WorkSchedule schedule = getOrThrow(id);
        if (Boolean.TRUE.equals(schedule.getIsDefault()))
            throw new BadRequestException("Jadwal default tidak bisa dinonaktifkan");
        schedule.setIsActive(false);
        workScheduleRepository.save(schedule);
        log.info("WorkSchedule dinonaktifkan: {}", schedule.getName());
    }

    @Transactional
    public void activate(UUID id) {
        WorkSchedule schedule = getOrThrow(id);
        schedule.setIsActive(true);
        workScheduleRepository.save(schedule);
        log.info("WorkSchedule diaktifkan: {}", schedule.getName());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void unsetCurrentDefault(UUID companyId) {
        workScheduleRepository.findByCompanyIdAndIsDefaultTrueAndIsActiveTrue(companyId)
                .ifPresent(s -> {
                    s.setIsDefault(false);
                    workScheduleRepository.save(s);
                });
    }

    private WorkSchedule getOrThrow(UUID id) {
        return workScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WorkSchedule tidak ditemukan: " + id));
    }
}
