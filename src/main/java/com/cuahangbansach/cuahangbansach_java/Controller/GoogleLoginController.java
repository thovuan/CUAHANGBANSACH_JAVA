package com.cuahangbansach.cuahangbansach_java.Controller;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Service.GoogleLoginService;
import com.cuahangbansach.cuahangbansach_java.Service.GuestIdentitySendMailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
public class GoogleLoginController {
    private static final Logger logger = LoggerFactory.getLogger(GoogleLoginController.class);
    private static final String CALLBACK_PATH = "/Identity/Guest/Google/Callback";
    private static final String STATE = "googleState";
    private static final String VERIFIER = "googleVerifier";

    @Autowired
    private GoogleLoginService googleLoginService;

    @Autowired
    private GuestIdentitySendMailService guestIdentitySendMailService;

    @GetMapping("/Identity/Guest/Google/Login")
    public String login(HttpSession session, RedirectAttributes redirect) {
        if (!googleLoginService.isConfigured()) {
            return backToLogin(redirect, "Đăng nhập bằng Google chưa được cấu hình");
        }
        String state = googleLoginService.randomToken();
        String verifier = googleLoginService.randomToken();
        session.setAttribute(STATE, state);
        session.setAttribute(VERIFIER, verifier);
        return "redirect:" + googleLoginService.buildAuthorizationUrl(redirectUri(), state, verifier);
    }

    @GetMapping(CALLBACK_PATH)
    public String callback(@RequestParam(required = false) String code,
                           @RequestParam(required = false) String state,
                           @RequestParam(required = false) String error,
                           HttpServletRequest request, RedirectAttributes redirect) {
        // state chỉ dùng được một lần, chống giả mạo yêu cầu đăng nhập
        HttpSession session = request.getSession();
        String expectedState = (String) session.getAttribute(STATE);
        String verifier = (String) session.getAttribute(VERIFIER);
        session.removeAttribute(STATE);
        session.removeAttribute(VERIFIER);

        if (expectedState == null || !expectedState.equals(state)) {
            return backToLogin(redirect, "Phiên đăng nhập Google không hợp lệ hoặc đã hết hạn, vui lòng thử lại");
        }
        if (error != null || code == null) {
            return backToLogin(redirect, "Bạn đã hủy đăng nhập bằng Google");
        }

        GoogleLoginService.LoginResult result;
        try {
            result = googleLoginService.findOrCreate(googleLoginService.fetchUser(code, redirectUri(), verifier));
        } catch (Exception ex) {
            logger.error("Đăng nhập bằng Google thất bại", ex);
            return backToLogin(redirect, "Không đăng nhập được bằng Google, vui lòng thử lại");
        }

        KHACH guest = result.guest();
        request.changeSessionId();
        session.setAttribute("guest", guest);
        if (!result.created()) return "redirect:/Home/index";

        guestIdentitySendMailService.Register_ChangePassComplete(guest.getEmail(), "Register Complete", guest, "Identity/Guest/RegisterComplete");
        redirect.addFlashAttribute("noticeMessage", "Đăng ký bằng Google thành công. Vui lòng bổ sung số điện thoại và địa chỉ.");
        return "redirect:/Identity/Guest/UpdateInformation";
    }

    private static String redirectUri() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(CALLBACK_PATH).toUriString();
    }

    private static String backToLogin(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute("errorMessage", message);
        return "redirect:/Identity/Guest/Login";
    }
}
