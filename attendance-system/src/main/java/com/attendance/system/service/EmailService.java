package com.attendance.system.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Value("${app.name:AttendanceSystem}")
    private String appName;

    /**
     * Kirim email aktivasi akun + QR code OTP.
     * @param companyName nama perusahaan (dipakai di otpauth label & issuer)
     */
    public void sendOtpSetup(String toEmail, String fullName, String companyName, String plaintextSecret) {
        try {
            String otpAuthUrl = buildOtpAuthUrl(toEmail, companyName, plaintextSecret);
            byte[] qrImageBytes = generateQrPngBytes(otpAuthUrl);

            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(toEmail);
            helper.setSubject("[" + companyName + "] Aktivasi Akun & Setup OTP");

            String html = """
                    <p>Halo <b>%s</b>,</p>
                    <p>Akun Anda telah berhasil dibuat di <b>%s</b>.</p>
                    <p>Scan QR code berikut menggunakan <b>Google Authenticator</b>:</p>
                    <p><img src="cid:qrcode" alt="QR Code OTP" width="250" height="250"/></p>
                    <p>Atau masukkan kunci manual berikut:</p>
                    <pre style="background:#f4f4f4;padding:10px;font-size:16px;letter-spacing:2px;">%s</pre>
                    <p>Kode OTP 6 digit dari aplikasi wajib digunakan setiap login.</p>
                    <p><b>Jangan bagikan kunci ini kepada siapapun.</b></p>
                    <p>Salam,<br/>%s</p>
                    """.formatted(fullName, companyName, plaintextSecret, companyName);

            helper.setText(html, true);
            helper.addInline("qrcode", new jakarta.mail.util.ByteArrayDataSource(qrImageBytes, "image/png"));
            mailSender.send(mime);
            log.info("Email OTP setup terkirim ke: {}", toEmail);
        } catch (Exception e) {
            log.error("Gagal mengirim email OTP ke {}: {}", toEmail, e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String buildOtpAuthUrl(String email, String companyName, String secret) {
        String label  = URLEncoder.encode(companyName + ":" + email, StandardCharsets.UTF_8);
        String issuer = URLEncoder.encode(companyName, StandardCharsets.UTF_8);
        return "otpauth://totp/" + label
                + "?secret=" + secret
                + "&issuer=" + issuer
                + "&algorithm=SHA1&digits=6&period=30";
    }

    private byte[] generateQrPngBytes(String content) throws Exception {
        var matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 300, 300);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }
}
