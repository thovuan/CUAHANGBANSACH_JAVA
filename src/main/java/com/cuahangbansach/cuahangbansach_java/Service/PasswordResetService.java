package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Model.NHANVIEN;
import com.cuahangbansach.cuahangbansach_java.Repository.GuestIdentityRepository;
import com.cuahangbansach.cuahangbansach_java.Repository.StaffIdentityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Đặt lại mật khẩu qua email cho khách (Guest) và nhân viên (Admin).
 * Liên kết được ký từ mật khẩu đang lưu, email và hạn dùng, nên tự mất hiệu lực khi
 * mật khẩu hoặc email thay đổi; không cần lưu mã vào database.
 */
@Service
public class PasswordResetService {
    public static final String GUEST = "Guest";

    private static final Duration LIFETIME = Duration.ofMinutes(30);
    private static final Duration RESEND_DELAY = Duration.ofMinutes(2);

    // Địa chỉ cố định trong cấu hình: không lấy từ header Host vì có thể bị giả mạo
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Autowired
    private GuestIdentityRepository guestRepository;

    @Autowired
    private StaffIdentityRepository staffRepository;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private BackgroundMailService backgroundMailService;

    private final Map<String, Instant> lastSent = new ConcurrentHashMap<>();

    private record Account(String area, String id, String username, String name, String email, String password) {}

    /** Gửi liên kết nếu tài khoản tồn tại và có email. Không báo kết quả để tránh dò tài khoản. */
    public void sendLink(String area, String username) {
        Account account = findByUsername(area, username);
        if (account == null || account.email() == null || account.email().isBlank() || !allowSend(account)) return;

        String expires = String.valueOf(Instant.now().plus(LIFETIME).getEpochSecond());
        String token = account.id() + "." + expires + "." + sign(account, expires);
        String link = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/Identity/{area}/ResetPassword").queryParam("token", "{token}")
                .encode().buildAndExpand(area, token).toUriString();
        backgroundMailService.send(account.email(), "Đặt lại mật khẩu", "Identity/ResetPasswordMail",
                Map.of("name", account.name() == null ? "" : account.name(), "username", account.username(),
                        "link", link, "minutes", LIFETIME.toMinutes()));
    }

    public boolean isValid(String area, String token) {
        return findByToken(area, token) != null;
    }

    /** Trả về false nếu liên kết sai, hết hạn hoặc đã dùng. */
    public boolean resetPassword(String area, String token, String newPassword) {
        Account account = findByToken(area, token);
        if (account == null) return false;

        String hash = passwordService.hash(newPassword);
        String subject = "Thông báo đã đổi mật khẩu thành công";
        if (GUEST.equals(area)) {
            KHACH guest = guestRepository.findById(account.id()).orElseThrow();
            guest.setMatkhau(hash);
            guestRepository.save(guest);
            backgroundMailService.send(guest.getEmail(), subject, "Identity/Guest/ChangePasswordComplete", Map.of("guest", guest));
        } else {
            NHANVIEN nv = staffRepository.findById(account.id()).orElseThrow();
            nv.setMatkhau(hash);
            staffRepository.save(nv);
            backgroundMailService.send(nv.getEmail(), subject, "Identity/Admin/ChangePasswordComplete", Map.of("nv", nv));
        }
        return true;
    }

    private Account findByToken(String area, String token) {
        String[] parts = token == null ? new String[0] : token.split("\\.");
        if (parts.length != 3) return null;
        Account account = GUEST.equals(area)
                ? toAccount(guestRepository.findById(parts[0]).orElse(null))
                : toAccount(staffRepository.findById(parts[0]).orElse(null));
        if (account == null || !MessageDigest.isEqual(sign(account, parts[1]).getBytes(), parts[2].getBytes())) return null;
        // Chữ ký đúng nên hạn dùng chắc chắn là số do hệ thống tạo
        return Instant.now().getEpochSecond() < Long.parseLong(parts[1]) ? account : null;
    }

    private Account findByUsername(String area, String username) {
        if (username == null || username.isBlank()) return null;
        return GUEST.equals(area)
                ? toAccount(guestRepository.GetByUsername(username.strip()))
                : toAccount(staffRepository.findByUserName(username.strip()));
    }

    // Khách vãng lai và tài khoản Google không có tên đăng nhập nên không đặt lại được mật khẩu
    private static Account toAccount(KHACH guest) {
        return guest == null || guest.getTendangnhap() == null ? null : new Account(GUEST, guest.getMakhachhang(),
                guest.getTendangnhap(), guest.getTenkhachhang(), guest.getEmail(), guest.getMatkhau());
    }

    private static Account toAccount(NHANVIEN nv) {
        return nv == null ? null : new Account("Admin", nv.getManhanvien(),
                nv.getTendangnhap(), nv.getTennhanvien(), nv.getEmail(), nv.getMatkhau());
    }

    private String sign(Account account, String expires) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(passwordService.signReset(String.join("\n",
                account.area(), account.id(), expires, String.valueOf(account.email()), String.valueOf(account.password()))));
    }

    private boolean allowSend(Account account) {
        Instant now = Instant.now();
        lastSent.values().removeIf(sent -> sent.plus(RESEND_DELAY).isBefore(now));
        return lastSent.putIfAbsent(account.area() + account.id(), now) == null;
    }
}
