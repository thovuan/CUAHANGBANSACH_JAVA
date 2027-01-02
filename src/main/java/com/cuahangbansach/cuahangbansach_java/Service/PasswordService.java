package com.cuahangbansach.cuahangbansach_java.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Băm mật khẩu: HMAC-SHA256 với pepper, sau đó Argon2id với salt ngẫu nhiên cho từng mật khẩu.
 * Salt và tham số nằm trong chuỗi băm; pepper chỉ nằm trong cấu hình, không lưu vào database.
 */
@Service
public class PasswordService {
    private static final int MIN_PEPPER_LENGTH = 32;
    private static final String HASH_PREFIX = "$argon2id$";

    // salt 16 byte, hash 32 byte, 1 luồng, 19 MiB bộ nhớ, 2 vòng lặp
    private final Argon2PasswordEncoder encoder = new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    private final SecretKeySpec pepper;

    public PasswordService(@Value("${password.pepper:}") String pepper) {
        if (pepper.strip().length() < MIN_PEPPER_LENGTH) {
            throw new IllegalStateException("Thiếu password.pepper (tối thiểu " + MIN_PEPPER_LENGTH
                    + " ký tự) trong secrets.properties, xem phần Cấu hình trong README.md");
        }
        this.pepper = new SecretKeySpec(pepper.strip().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    public String hash(String rawPassword) {
        return encoder.encode(applyPepper(rawPassword));
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) return false;
        if (storedPassword.startsWith(HASH_PREFIX)) {
            return encoder.matches(applyPepper(rawPassword), storedPassword);
        }
        // Tài khoản cũ chưa được băm mật khẩu. Xóa nhánh này sau khi đã băm hết dữ liệu cũ.
        return MessageDigest.isEqual(rawPassword.getBytes(StandardCharsets.UTF_8),
                storedPassword.getBytes(StandardCharsets.UTF_8));
    }

    /** Chữ ký cho liên kết đặt lại mật khẩu, dùng khóa riêng suy ra từ pepper. */
    public byte[] signReset(String data) {
        return hmac(new SecretKeySpec(hmac(pepper, "password-reset-link"), "HmacSHA256"), data);
    }

    private String applyPepper(String rawPassword) {
        return Base64.getEncoder().encodeToString(hmac(pepper, rawPassword));
    }

    private static byte[] hmac(SecretKeySpec key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
