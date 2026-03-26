package com.attendance.system.util;

import org.apache.commons.codec.binary.Base32;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.time.Instant;

@Component
public class TotpUtil {

    /**
     * Generate token TOTP saat ini dari secret (plaintext base32).
     */
    public String generateToken(String base32Secret, int period, int digits) {
        try {
            byte[] key       = new Base32().decode(base32Secret.toUpperCase());
            long   timeStep  = Instant.now().getEpochSecond() / period;
            byte[] data      = ByteBuffer.allocate(8).putLong(timeStep).array();

            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int code   = ((hash[offset]     & 0x7F) << 24)
                       | ((hash[offset + 1] & 0xFF) << 16)
                       | ((hash[offset + 2] & 0xFF) << 8)
                       |  (hash[offset + 3] & 0xFF);

            int otp = code % (int) Math.pow(10, digits);
            return String.format("%0" + digits + "d", otp);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal generate TOTP token", e);
        }
    }

    /**
     * Validasi token — toleransi 1 step sebelum/sesudah (±30 detik).
     */
    public boolean validateToken(String base32Secret, String submittedToken,
                                  int period, int digits) {
        try {
            byte[] key = new Base32().decode(base32Secret.toUpperCase());
            long   now = Instant.now().getEpochSecond() / period;

            for (long step = now - 1; step <= now + 1; step++) {
                byte[] data = ByteBuffer.allocate(8).putLong(step).array();
                Mac mac = Mac.getInstance("HmacSHA1");
                mac.init(new SecretKeySpec(key, "HmacSHA1"));
                byte[] hash = mac.doFinal(data);

                int offset = hash[hash.length - 1] & 0x0F;
                int code   = ((hash[offset]     & 0x7F) << 24)
                           | ((hash[offset + 1] & 0xFF) << 16)
                           | ((hash[offset + 2] & 0xFF) << 8)
                           |  (hash[offset + 3] & 0xFF);

                int otp = code % (int) Math.pow(10, digits);
                String expected = String.format("%0" + digits + "d", otp);
                if (expected.equals(submittedToken)) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Sisa detik hingga token berikutnya.
     */
    public long remainingSeconds(int period) {
        return period - (Instant.now().getEpochSecond() % period);
    }

    /**
     * Generate secret base32 baru (untuk kantor baru).
     */
    public String generateSecret() {
        byte[] buffer = new byte[20];
        new java.security.SecureRandom().nextBytes(buffer);
        return new Base32().encodeToString(buffer).replace("=", "");
    }
}