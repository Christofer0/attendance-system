package com.attendance.system.dto.response.office;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class QrResponse {

    private UUID officeId;
    private String officeName;

    /** Token TOTP saat ini (6 digit) */
    private String token;

    /** Sisa waktu valid token dalam detik */
    private long remainingSeconds;

    /** Period refresh QR (detik), default 30 */
    private int period;
}