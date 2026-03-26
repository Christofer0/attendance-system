package com.attendance.system.service;

import com.attendance.system.dto.request.auth.ChangePasswordRequest;
import com.attendance.system.dto.request.auth.LoginRequest;
import com.attendance.system.dto.request.auth.RefreshTokenRequest;
import com.attendance.system.dto.request.auth.RegisterRequest;
import com.attendance.system.dto.response.auth.AuthResponse;
import com.attendance.system.exception.BadRequestException;
import com.attendance.system.exception.ConflictException;
import com.attendance.system.exception.ResourceNotFoundException;
import com.attendance.system.exception.UnauthorizedException;
import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.Department;
import com.attendance.system.model.entities.Employee;
import com.attendance.system.model.entities.User;
import com.attendance.system.model.entities.WorkSchedule;
import com.attendance.system.model.enums.UserRole;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.repository.DepartmentRepository;
import com.attendance.system.repository.EmployeeRepository;
import com.attendance.system.repository.UserRepository;
import com.attendance.system.repository.WorkScheduleRepository;
import com.attendance.system.security.LoginRateLimiter;
import com.attendance.system.security.jwt.JwtUtil;
import com.attendance.system.security.jwt.UserPrincipal;
import com.attendance.system.util.AesUtil;
import com.attendance.system.util.TotpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository         userRepository;
    private final CompanyRepository      companyRepository;
    private final EmployeeRepository     employeeRepository;
    private final DepartmentRepository   departmentRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final JwtUtil                jwtUtil;
    private final PasswordEncoder        passwordEncoder;
    private final LoginRateLimiter       loginRateLimiter;
    private final TotpUtil               totpUtil;
    private final AesUtil                aesUtil;
    private final EmailService           emailService;

    // ── Login ─────────────────────────────────────────────────────────────────

    @Transactional
    public AuthResponse login(LoginRequest request, String clientIp) {
        loginRateLimiter.checkBlocked(clientIp, request.getEmail());

        Company company = companyRepository.findBySlug(request.getCompanySlug())
                .orElseThrow(() -> new ResourceNotFoundException("Perusahaan tidak ditemukan: " + request.getCompanySlug()));

        if (!Boolean.TRUE.equals(company.getIsActive()))
            throw new UnauthorizedException("Akun perusahaan tidak aktif");

        User user = userRepository.findByCompanyIdAndEmail(company.getId(), request.getEmail())
                .orElseThrow(() -> {
                    loginRateLimiter.recordFailure(clientIp, request.getEmail());
                    return new UnauthorizedException("Email atau password salah");
                });

        if (!Boolean.TRUE.equals(user.getIsActive()))
            throw new UnauthorizedException("Akun tidak aktif, hubungi administrator");

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            loginRateLimiter.recordFailure(clientIp, request.getEmail());
            throw new UnauthorizedException("Email atau password salah");
        }

        // Validasi OTP jika sudah diaktifkan
        if (Boolean.TRUE.equals(user.getOtpEnabled())) {
            if (request.getOtp() == null || request.getOtp().isBlank()) {
                throw new UnauthorizedException("OTP wajib diisi");
            }
            String plainSecret = aesUtil.decrypt(user.getOtpSecret());
            if (!totpUtil.validateToken(plainSecret, request.getOtp(), 30, 6)) {
                loginRateLimiter.recordFailure(clientIp, request.getEmail());
                throw new UnauthorizedException("OTP tidak valid atau sudah kadaluarsa");
            }
        }

        loginRateLimiter.recordSuccess(clientIp, request.getEmail());
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);

        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken  = jwtUtil.generateAccessToken(principal);
        String refreshToken = jwtUtil.generateRefreshToken(principal);

        Employee employee = null;
        if (user.getRole() != UserRole.super_admin)
            employee = employeeRepository.findByUserId(user.getId()).orElse(null);

        log.info("User login berhasil: {} | company: {}", user.getEmail(), company.getSlug());
        return buildAuthResponse(accessToken, refreshToken, user, employee, company);
    }

    // ── Register ──────────────────────────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Company company = companyRepository.findBySlug(request.getCompanySlug())
                .orElseThrow(() -> new ResourceNotFoundException("Perusahaan tidak ditemukan: " + request.getCompanySlug()));

        if (!Boolean.TRUE.equals(company.getIsActive()))
            throw new UnauthorizedException("Akun perusahaan tidak aktif");

        if (userRepository.existsByCompanyIdAndEmail(company.getId(), request.getEmail()))
            throw new ConflictException("Email sudah terdaftar");

        String employeeNumber = (request.getEmployeeNumber() != null && !request.getEmployeeNumber().isBlank())
                ? request.getEmployeeNumber()
                : generateEmployeeNumber(company.getId());

        if (employeeRepository.existsByCompanyIdAndEmployeeNumber(company.getId(), employeeNumber))
            throw new ConflictException("Nomor karyawan sudah terdaftar");

        Department department = null;
        if (request.getDepartmentId() != null)
            department = departmentRepository.findByIdAndIsActiveTrue(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Departemen tidak ditemukan"));

        WorkSchedule schedule = null;
        if (request.getWorkScheduleId() != null)
            schedule = workScheduleRepository.findByIdAndIsActiveTrue(request.getWorkScheduleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Jadwal kerja tidak ditemukan"));

        // Generate & enkripsi OTP secret
        String plainSecret      = totpUtil.generateSecret();
        String encryptedSecret  = aesUtil.encrypt(plainSecret);

        User user = User.builder()
                .company(company)
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .otpSecret(encryptedSecret)
                .otpEnabled(true)
                .isActive(true)
                .build();
        userRepository.saveAndFlush(user);

        // Kirim QR code ke email
        emailService.sendOtpSetup(user.getEmail(), request.getFullName(), company.getName(), plainSecret);

        Employee employee = Employee.builder()
                .user(user)
                .company(company)
                .department(department)
                .workSchedule(schedule)
                .employeeNumber(employeeNumber)
                .fullName(request.getFullName())
                .position("Employee")
                .phone(request.getPhone())
                .isActive(true)
                .build();
        employeeRepository.saveAndFlush(employee);

        UserPrincipal principal = UserPrincipal.from(user);
        String accessToken  = jwtUtil.generateAccessToken(principal);
        String refreshToken = jwtUtil.generateRefreshToken(principal);

        log.info("User baru terdaftar: {} | company: {}", user.getEmail(), company.getSlug());
        return buildAuthResponse(accessToken, refreshToken, user, employee, company);
    }

    // ── Reset OTP ─────────────────────────────────────────────────────────────

    @Transactional
    public void resetOtp(UUID userId) {
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        String plainSecret     = totpUtil.generateSecret();
        String encryptedSecret = aesUtil.encrypt(plainSecret);

        user.setOtpSecret(encryptedSecret);
        user.setOtpEnabled(true);
        userRepository.save(user);

        String fullName = employeeRepository.findByUserId(userId)
                .map(e -> e.getFullName())
                .orElse(user.getEmail());

        emailService.sendOtpSetup(user.getEmail(), fullName, user.getCompany().getName(), plainSecret);
        log.info("OTP di-reset untuk user: {}", user.getEmail());
    }

    // ── Refresh Token ─────────────────────────────────────────────────────────

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String token = request.getRefreshToken();

        if (!jwtUtil.validateToken(token))
            throw new UnauthorizedException("Refresh token tidak valid atau sudah kadaluarsa");

        if (!jwtUtil.isRefreshToken(token))
            throw new UnauthorizedException("Token bukan refresh token");

        UUID userId = jwtUtil.getUserId(token);
        User user   = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new UnauthorizedException("User tidak ditemukan atau tidak aktif"));

        UserPrincipal principal   = UserPrincipal.from(user);
        String newAccessToken  = jwtUtil.generateAccessToken(principal);
        String newRefreshToken = jwtUtil.generateRefreshToken(principal);

        Company  company  = user.getCompany();
        Employee employee = null;
        if (user.getRole() != UserRole.super_admin)
            employee = employeeRepository.findByUserId(user.getId()).orElse(null);

        return buildAuthResponse(newAccessToken, newRefreshToken, user, employee, company);
    }

    // ── Change Password ───────────────────────────────────────────────────────

    @Transactional
    public void changePassword(UserPrincipal currentUser, ChangePasswordRequest request) {
        User user = userRepository.findByIdAndIsActiveTrue(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash()))
            throw new BadRequestException("Password lama tidak sesuai");

        if (request.getOldPassword().equals(request.getNewPassword()))
            throw new BadRequestException("Password baru tidak boleh sama dengan password lama");

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.saveAndFlush(user);
        log.info("Password berhasil diubah untuk user: {}", user.getEmail());
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    public void logout(UserPrincipal currentUser, String accessToken) {
        log.info("User logout: {}", currentUser.getEmail());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String generateEmployeeNumber(UUID companyId) {
        String candidate;
        do {
            candidate = "EMP" + System.currentTimeMillis() % 1_000_000;
        } while (employeeRepository.existsByCompanyIdAndEmployeeNumber(companyId, candidate));
        return candidate;
    }

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken,
                                           User user, Employee employee, Company company) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getAccessTokenExpirationMs() / 1000)
                .userId(user.getId())
                .employeeId(employee != null ? employee.getId() : null)
                .email(user.getEmail())
                .fullName(employee != null ? employee.getFullName() : user.getEmail())
                .role(user.getRole())
                .companyId(company.getId())
                .companyName(company.getName())
                .build();
    }
}
