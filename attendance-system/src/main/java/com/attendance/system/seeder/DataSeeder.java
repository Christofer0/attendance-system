package com.attendance.system.seeder;

import com.attendance.system.model.entities.Company;
import com.attendance.system.model.entities.User;
import com.attendance.system.model.enums.UserRole;
import com.attendance.system.repository.CompanyRepository;
import com.attendance.system.repository.UserRepository;
import com.attendance.system.service.EmailService;
import com.attendance.system.util.AesUtil;
import com.attendance.system.util.TotpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CompanyRepository companyRepository;
    private final UserRepository    userRepository;
    private final PasswordEncoder   passwordEncoder;
    private final TotpUtil          totpUtil;
    private final AesUtil           aesUtil;
    private final EmailService      emailService;

    @Override
    @Transactional
    public void run(String... args) {
        seedSuperAdmin();
    }

    private void seedSuperAdmin() {
        final String slug  = "system";
        final String email = "brilliancw30@gmail.com";

        if (companyRepository.findBySlug(slug)
                .flatMap(c -> userRepository.findByCompanyIdAndEmail(c.getId(), email))
                .isPresent()) {
            log.info("Super admin sudah ada, skip seeding.");
            return;
        }

        Company company = companyRepository.findBySlug(slug).orElseGet(() ->
                companyRepository.save(Company.builder()
                        .name("System")
                        .slug(slug)
                        .email("system@system.local")
                        .build()));

        String plainSecret     = totpUtil.generateSecret();
        String encryptedSecret = aesUtil.encrypt(plainSecret);

        User superAdmin = User.builder()
                .company(company)
                .email(email)
                .passwordHash(passwordEncoder.encode("abcd1234"))
                .role(UserRole.super_admin)
                .otpSecret(encryptedSecret)
                .otpEnabled(true)
                .isActive(true)
                .build();
        userRepository.save(superAdmin);

        emailService.sendOtpSetup(email, "Super Admin", company.getName(), plainSecret);

        log.info("=======================================================");
        log.info("Super admin berhasil di-seed.");
        log.info("Email    : {}", email);
        log.info("Password : abcd1234");
        log.info("OTP QR   : dikirim ke email {}", email);
        log.info("=======================================================");
    }
}
