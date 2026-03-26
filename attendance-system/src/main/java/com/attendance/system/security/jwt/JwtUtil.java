package com.attendance.system.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Utility untuk generate dan validasi JWT.
 *
 * Properties yang dibutuhkan di application.properties / application.yml:
 *   jwt.secret          = string panjang min 64 karakter (HS512)
 *   jwt.access-token-expiration-ms  = 900000      (15 menit)
 *   jwt.refresh-token-expiration-ms = 604800000   (7 hari)
 */
@Slf4j
@Component
public class JwtUtil {

    private static final String CLAIM_COMPANY_ID = "companyId";
    private static final String CLAIM_ROLE       = "role";
    private static final String CLAIM_TYPE       = "type";
    private static final String TYPE_ACCESS      = "access";
    private static final String TYPE_REFRESH     = "refresh";

    private final SecretKey secretKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration-ms:900000}") long accessExp,
            @Value("${jwt.refresh-token-expiration-ms:604800000}") long refreshExp) {
        this.secretKey                = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationMs  = accessExp;
        this.refreshTokenExpirationMs = refreshExp;
    }

    // ── Generate ─────────────────────────────────────────────────────────────

    public String generateAccessToken(UserPrincipal principal) {
        return buildToken(principal, TYPE_ACCESS, accessTokenExpirationMs);
    }

    public String generateRefreshToken(UserPrincipal principal) {
        return buildToken(principal, TYPE_REFRESH, refreshTokenExpirationMs);
    }

    private String buildToken(UserPrincipal principal, String type, long expirationMs) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(principal.getId().toString())
                .claim(CLAIM_COMPANY_ID, principal.getCompanyId().toString())
                .claim(CLAIM_ROLE, principal.getRole().name())
                .claim(CLAIM_TYPE, type)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    // ── Parse ────────────────────────────────────────────────────────────────

    public Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID getUserId(String token) {
        return UUID.fromString(parseAllClaims(token).getSubject());
    }

    public UUID getCompanyId(String token) {
        return UUID.fromString(parseAllClaims(token).get(CLAIM_COMPANY_ID, String.class));
    }

    public String getRole(String token) {
        return parseAllClaims(token).get(CLAIM_ROLE, String.class);
    }

    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(parseAllClaims(token).get(CLAIM_TYPE, String.class));
    }

    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(parseAllClaims(token).get(CLAIM_TYPE, String.class));
    }

    public long getAccessTokenExpirationMs() {
        return accessTokenExpirationMs;
    }

    // ── Validate ─────────────────────────────────────────────────────────────

    public boolean validateToken(String token) {
        try {
            parseAllClaims(token);
            return true;
        } catch (ExpiredJwtException ex) {
            log.warn("JWT expired: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.warn("JWT unsupported: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.warn("JWT malformed: {}", ex.getMessage());
        } catch (SecurityException ex) {
            log.warn("JWT signature invalid: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.warn("JWT claims empty: {}", ex.getMessage());
        }
        return false;
    }
}