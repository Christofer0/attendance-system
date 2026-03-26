package com.attendance.system.service;

import com.attendance.system.dto.request.employee.EmployeeOfficeRequest;
import com.attendance.system.dto.request.employee.EmployeeRequest;
import com.attendance.system.dto.response.employee.EmployeeOfficeResponse;
import com.attendance.system.dto.response.employee.EmployeeResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.mapper.EmployeeMapper;
import com.attendance.system.mapper.EmployeeOfficeMapper;
import com.attendance.system.model.entities.*;
import com.attendance.system.repository.*;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.util.AesUtil;
import com.attendance.system.util.TotpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository                 employeeRepository;
    private final UserRepository                     userRepository;
    private final CompanyRepository                  companyRepository;
    private final DepartmentRepository               departmentRepository;
    private final WorkScheduleRepository             workScheduleRepository;
    private final EmployeeOfficeAssignmentRepository officeAssignmentRepository;
    private final OfficeLocationRepository           officeLocationRepository;
    private final EmployeeMapper                     employeeMapper;
    private final EmployeeOfficeMapper               employeeOfficeMapper;
    private final PasswordEncoder                    passwordEncoder;
    private final TotpUtil                           totpUtil;
    private final AesUtil                            aesUtil;
    private final EmailService           emailService;

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findByCompany(UUID companyId) {
        return employeeRepository.findAllActiveWithDetails(companyId)
                .stream().map(employeeMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(UUID id) {
        return employeeMapper.toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findMe(UserPrincipal principal) {
        Employee employee = employeeRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Data karyawan tidak ditemukan"));
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company tidak ditemukan: " + request.getCompanyId()));

        if (userRepository.existsByCompanyIdAndEmail(company.getId(), request.getEmail()))
            throw new ConflictException("Email sudah terdaftar: " + request.getEmail());

        if (employeeRepository.existsByCompanyIdAndEmployeeNumber(company.getId(), request.getEmployeeNumber()))
            throw new ConflictException("Nomor karyawan sudah terdaftar: " + request.getEmployeeNumber());

        Department department = request.getDepartmentId() != null
                ? departmentRepository.findByIdAndIsActiveTrue(request.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Departemen tidak ditemukan"))
                : null;

        WorkSchedule schedule = request.getWorkScheduleId() != null
                ? workScheduleRepository.findByIdAndIsActiveTrue(request.getWorkScheduleId())
                        .orElseThrow(() -> new ResourceNotFoundException("Jadwal kerja tidak ditemukan"))
                : null;

        String plainSecret     = totpUtil.generateSecret();
        String encryptedSecret = aesUtil.encrypt(plainSecret);

        User user = User.builder()
                .company(company)
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : com.attendance.system.model.enums.UserRole.employee)
                .otpSecret(encryptedSecret)
                .otpEnabled(true)
                .isActive(true)
                .build();
        userRepository.saveAndFlush(user);

        emailService.sendOtpSetup(user.getEmail(), request.getFullName(), company.getName(), plainSecret);

        Employee employee = Employee.builder()
                .user(user)
                .company(company)
                .department(department)
                .workSchedule(schedule)
                .employeeNumber(request.getEmployeeNumber())
                .fullName(request.getFullName())
                .position(request.getPosition())
                .phone(request.getPhone())
                .joinDate(request.getJoinDate())
                .isActive(true)
                .build();
        Employee saved = employeeRepository.saveAndFlush(employee);

        log.info("Employee dibuat: {} | company: {}", saved.getFullName(), company.getSlug());
        return employeeMapper.toResponse(saved);
    }

    @Transactional
    public EmployeeResponse update(UUID id, EmployeeRequest request) {
        Employee employee = getOrThrow(id);

        Department department = request.getDepartmentId() != null
                ? departmentRepository.findByIdAndIsActiveTrue(request.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Departemen tidak ditemukan"))
                : null;

        WorkSchedule schedule = request.getWorkScheduleId() != null
                ? workScheduleRepository.findByIdAndIsActiveTrue(request.getWorkScheduleId())
                        .orElseThrow(() -> new ResourceNotFoundException("Jadwal kerja tidak ditemukan"))
                : null;

        employee.setFullName(request.getFullName());
        employee.setPosition(request.getPosition());
        employee.setPhone(request.getPhone());
        employee.setJoinDate(request.getJoinDate());
        employee.setDepartment(department);
        employee.setWorkSchedule(schedule);

        Employee saved = employeeRepository.saveAndFlush(employee);
        log.info("Employee diupdate: {}", saved.getFullName());
        return employeeMapper.toResponse(saved);
    }

    @Transactional
    public void deactivate(UUID id) {
        Employee employee = getOrThrow(id);
        employee.setIsActive(false);
        employee.getUser().setIsActive(false);
        employeeRepository.save(employee);
        log.info("Employee dinonaktifkan: {}", employee.getFullName());
    }

    @Transactional
    public void activate(UUID id) {
        Employee employee = getOrThrow(id);
        employee.setIsActive(true);
        employee.getUser().setIsActive(true);
        employeeRepository.save(employee);
        log.info("Employee diaktifkan: {}", employee.getFullName());
    }

    // ── Office Assignments ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<EmployeeOfficeResponse> findOfficesByEmployee(UUID employeeId) {
        return officeAssignmentRepository.findByEmployeeIdAndUnassignedAtIsNull(employeeId)
                .stream().map(employeeOfficeMapper::toResponse).toList();
    }

    @Transactional
    public EmployeeOfficeResponse assignOffice(UUID employeeId, EmployeeOfficeRequest request) {
        Employee employee = getOrThrow(employeeId);

        if (officeAssignmentRepository.existsByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(
                employeeId, request.getOfficeLocationId()))
            throw new ConflictException("Karyawan sudah terdaftar di kantor ini");

        OfficeLocation office = officeLocationRepository.findByIdAndIsActiveTrue(request.getOfficeLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Kantor tidak ditemukan"));

        if (request.isPrimary()) {
            officeAssignmentRepository.findByEmployeeIdAndIsPrimaryTrueAndUnassignedAtIsNull(employeeId)
                    .ifPresent(a -> {
                        a.setIsPrimary(false);
                        officeAssignmentRepository.save(a);
                    });
        }

        EmployeeOfficeAssignment saved = officeAssignmentRepository.saveAndFlush(
                EmployeeOfficeAssignment.builder()
                        .employee(employee)
                        .officeLocation(office)
                        .isPrimary(request.isPrimary())
                        .build());

        log.info("Employee {} di-assign ke kantor {}", employee.getFullName(), office.getName());
        return employeeOfficeMapper.toResponse(saved);
    }

    @Transactional
    public void unassignOffice(UUID employeeId, UUID officeLocationId) {
        EmployeeOfficeAssignment assignment = officeAssignmentRepository
                .findByEmployeeIdAndOfficeLocationIdAndUnassignedAtIsNull(employeeId, officeLocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment tidak ditemukan"));

        if (Boolean.TRUE.equals(assignment.getIsPrimary()))
            throw new BadRequestException("Unassign primary office tidak diizinkan, set primary baru terlebih dahulu");

        assignment.setUnassignedAt(OffsetDateTime.now());
        officeAssignmentRepository.save(assignment);
        log.info("Employee {} di-unassign dari kantor {}", employeeId, officeLocationId);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Employee getOrThrow(UUID id) {
        return employeeRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee tidak ditemukan: " + id));
    }
}
