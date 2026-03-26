package com.attendance.system.security;

import com.attendance.system.exception.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Brute-force protection dengan 3 lapis validasi:
 *
 * 1. Per-attempt global  → key: "bf:attempt:{ip}:{email}"   — max 3x gagal → block N menit
 * 2. Per-IP              → key: "bf:ip:{ip}"                — max 10x gagal dari 1 IP → block lebih lama
 * 3. Per-email+IP        → key: "bf:email_ip:{email}:{ip}"  — max 5x gagal kombinasi → block N menit
 */
@Component
@RequiredArgsConstructor
public class LoginRateLimiter {

    private final StringRedisTemplate redis;

    @Value("${brute-force.max-attempts:3}")
    private int maxAttempts;

    @Value("${brute-force.block-duration-minutes:5}")
    private long blockMinutes;

    // ── Key builders ──────────────────────────────────────────────────────────

    private String attemptKey(String ip, String email) {
        return "bf:attempt:" + ip + ":" + email;
    }

    private String ipKey(String ip) {
        return "bf:ip:" + ip;
    }

    private String emailIpKey(String email, String ip) {
        return "bf:email_ip:" + email + ":" + ip;
    }

    private String blockedKey(String base) {
        return base + ":blocked";
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Cek apakah request boleh dilanjutkan. Lempar TooManyRequestsException jika diblokir.
     */
    public void checkBlocked(String ip, String email) {
        checkKey(blockedKey(attemptKey(ip, email)),
                "Terlalu banyak percobaan login. Coba lagi beberapa menit kemudian.");
        checkKey(blockedKey(ipKey(ip)),
                "IP Anda diblokir sementara karena terlalu banyak percobaan. Coba lagi nanti.");
        checkKey(blockedKey(emailIpKey(email, ip)),
                "Kombinasi email dan IP ini diblokir sementara. Coba lagi beberapa menit kemudian.");
    }

    /**
     * Catat percobaan login gagal dan blokir jika melebihi batas.
     */
    public void recordFailure(String ip, String email) {
        incrementAndBlock(attemptKey(ip, email), maxAttempts, blockMinutes);
        incrementAndBlock(ipKey(ip), 10, blockMinutes * 3L);
        incrementAndBlock(emailIpKey(email, ip), 5, blockMinutes);
    }

    /**
     * Reset counter setelah login berhasil.
     */
    public void recordSuccess(String ip, String email) {
        redis.delete(attemptKey(ip, email));
        redis.delete(blockedKey(attemptKey(ip, email)));
        redis.delete(emailIpKey(email, ip));
        redis.delete(blockedKey(emailIpKey(email, ip)));
        // IP counter tidak di-reset agar tidak mudah di-bypass
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void checkKey(String blockedKey, String message) {
        if (Boolean.TRUE.equals(redis.hasKey(blockedKey))) {
            Long ttl = redis.getExpire(blockedKey, TimeUnit.SECONDS);
            long remaining = ttl != null && ttl > 0 ? ttl : blockMinutes * 60;
            long minutes = (remaining + 59) / 60;
            throw new TooManyRequestsException(message + " (tunggu ±" + minutes + " menit)");
        }
    }

    private void incrementAndBlock(String counterKey, int limit, long blockDurationMinutes) {
        Long count = redis.opsForValue().increment(counterKey);
        if (count == 1) {
            // Set TTL pada counter agar auto-expire
            redis.expire(counterKey, Duration.ofMinutes(blockDurationMinutes * 2));
        }
        if (count != null && count >= limit) {
            redis.opsForValue().set(blockedKey(counterKey), "1",
                    Duration.ofMinutes(blockDurationMinutes));
        }
    }
}
