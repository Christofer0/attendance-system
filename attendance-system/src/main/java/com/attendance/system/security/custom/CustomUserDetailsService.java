package com.attendance.system.security.custom;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.attendance.system.model.entities.User;
import com.attendance.system.repository.UserRepository;
import com.attendance.system.security.jwt.UserPrincipal;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Dipanggil oleh JwtAuthenticationFilter dengan userId (UUID) sebagai key.
     * Dipanggil oleh AuthenticationManager dengan email sebagai key (saat login).
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userIdOrEmail) throws UsernameNotFoundException {
        User user;

        // JWT filter memanggil dengan UUID string
        try {
            UUID userId = UUID.fromString(userIdOrEmail);
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan: " + userIdOrEmail));
        } catch (IllegalArgumentException ex) {
            // Login form memanggil dengan email — fallback (jarang dipakai langsung)
            throw new UsernameNotFoundException("Format ID tidak valid: " + userIdOrEmail);
        }

        return UserPrincipal.from(user);
    }

    /**
     * Digunakan saat proses login: cari user berdasarkan companyId + email.
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByCompanyAndEmail(UUID companyId, String email) {
        User user = userRepository.findByCompanyIdAndEmail(companyId, email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User tidak ditemukan dengan email: " + email));
        return UserPrincipal.from(user);
    }
}