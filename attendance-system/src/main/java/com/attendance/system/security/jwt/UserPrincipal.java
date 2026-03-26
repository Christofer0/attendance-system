package com.attendance.system.security.jwt;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.attendance.system.model.entities.User;
import com.attendance.system.model.enums.UserRole;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Implementasi UserDetails yang membungkus entity User.
 * Disimpan di SecurityContext setelah autentikasi berhasil.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final UUID id;
    private final UUID companyId;
    private final String email;
    private final String passwordHash;
    private final UserRole role;
    private final boolean active;

    public UserPrincipal(User user) {
        this.id           = user.getId();
        this.companyId    = user.getCompany().getId();
        this.email        = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.role         = user.getRole();
        this.active       = Boolean.TRUE.equals(user.getIsActive());
    }

    // factory method
    public static UserPrincipal from(User user) {
        return new UserPrincipal(user);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name().toUpperCase()));
    }

    @Override public String getPassword()   { return passwordHash; }
    @Override public String getUsername()   { return email; }

    @Override public boolean isAccountNonExpired()    { return true; }
    @Override public boolean isAccountNonLocked()     { return true; }
    @Override public boolean isCredentialsNonExpired(){ return true; }
    @Override public boolean isEnabled()              { return active; }
}