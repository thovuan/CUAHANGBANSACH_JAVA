package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Repository.GuestIdentityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

/**
 * Đăng nhập bằng Google cho khách (OAuth 2.0 Authorization Code + PKCE).
 * Thông tin người dùng được lấy trực tiếp từ Google qua HTTPS, không nhận từ trình duyệt.
 */
@Service
public class GoogleLoginService {
    // Cột sdt và diachi bắt buộc có giá trị; dùng chung giá trị tạm với khách vãng lai ở giỏ hàng
    public static final String TEMP_PHONE = "0123456789";
    public static final String TEMP_ADDRESS = "Unk";

    private static final int MAX_NAME_LENGTH = 50;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${google.client-id:}")
    private String clientId;

    @Value("${google.client-secret:}")
    private String clientSecret;

    @Value("${google.auth-uri:https://accounts.google.com/o/oauth2/v2/auth}")
    private String authUri;

    @Value("${google.token-uri:https://oauth2.googleapis.com/token}")
    private String tokenUri;

    @Value("${google.userinfo-uri:https://openidconnect.googleapis.com/v1/userinfo}")
    private String userinfoUri;

    @Autowired
    private GuestIdentityRepository guestIdentityRepository;

    private final RestClient restClient = createRestClient();

    public record GoogleUser(String id, String email, String name) {}

    public record LoginResult(KHACH guest, boolean created) {}

    public boolean isConfigured() {
        return !clientId.isBlank() && !clientSecret.isBlank();
    }

    /** Chuỗi ngẫu nhiên dùng cho state và PKCE code verifier. */
    public String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return base64Url(bytes);
    }

    public String buildAuthorizationUrl(String redirectUri, String state, String codeVerifier) {
        return UriComponentsBuilder.fromUriString(authUri)
                .queryParam("client_id", "{clientId}")
                .queryParam("redirect_uri", "{redirectUri}")
                .queryParam("response_type", "code")
                .queryParam("scope", "{scope}")
                .queryParam("state", "{state}")
                .queryParam("code_challenge", "{challenge}")
                .queryParam("code_challenge_method", "S256")
                .queryParam("prompt", "select_account")
                .encode()
                .buildAndExpand(Map.of(
                        "clientId", clientId,
                        "redirectUri", redirectUri,
                        "scope", "openid email profile",
                        "state", state,
                        "challenge", sha256(codeVerifier)))
                .toUriString();
    }

    public GoogleUser fetchUser(String code, String redirectUri, String codeVerifier) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("code_verifier", codeVerifier);

        Map<?, ?> token = restClient.post().uri(tokenUri)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve().body(Map.class);
        if (token == null || !(token.get("access_token") instanceof String accessToken)) {
            throw new IllegalStateException("Google không trả về access token");
        }

        Map<?, ?> info = restClient.get().uri(userinfoUri)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().body(Map.class);
        if (info == null || !(info.get("sub") instanceof String id) || id.isBlank()
                || !(info.get("email") instanceof String email) || email.isBlank()) {
            throw new IllegalStateException("Google không trả về đủ thông tin tài khoản");
        }
        if (!"true".equals(String.valueOf(info.get("email_verified")))) {
            throw new IllegalStateException("Email của tài khoản Google chưa được xác minh");
        }
        return new GoogleUser(id, email, info.get("name") instanceof String name ? name : "");
    }

    /**
     * Tìm khách theo mã Google, chưa có thì tạo mới với tên đăng nhập và mật khẩu để trống.
     * Không tự gộp với tài khoản cũ trùng email: email lúc đăng ký thường không được xác minh
     * và nhiều khách có thể dùng chung một email.
     */
    public LoginResult findOrCreate(GoogleUser user) {
        Optional<KHACH> existing = guestIdentityRepository.findByGoogleid(user.id());
        if (existing.isPresent()) return new LoginResult(existing.get(), false);

        KHACH khach = new KHACH();
        khach.setMakhachhang(newCustomerId());
        khach.setTenkhachhang(displayName(user));
        khach.setEmail(user.email());
        khach.setGoogleid(user.id());
        khach.setSdt(TEMP_PHONE);
        khach.setDiachi(TEMP_ADDRESS);
        try {
            return new LoginResult(guestIdentityRepository.save(khach), true);
        } catch (DataIntegrityViolationException ex) {
            // Hai yêu cầu đăng nhập lần đầu chạy cùng lúc: dùng tài khoản vừa được tạo
            return new LoginResult(guestIdentityRepository.findByGoogleid(user.id()).orElseThrow(() -> ex), false);
        }
    }

    private static String newCustomerId() {
        return "KH" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + String.format("%04d", RANDOM.nextInt(10000));
    }

    private static String displayName(GoogleUser user) {
        String name = user.name().isBlank() ? user.email().split("@")[0] : user.name().strip();
        return name.codePointCount(0, name.length()) <= MAX_NAME_LENGTH
                ? name : name.substring(0, name.offsetByCodePoints(0, MAX_NAME_LENGTH));
    }

    private static String sha256(String value) {
        try {
            return base64Url(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static RestClient createRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(10000);
        return RestClient.builder().requestFactory(factory).build();
    }
}
