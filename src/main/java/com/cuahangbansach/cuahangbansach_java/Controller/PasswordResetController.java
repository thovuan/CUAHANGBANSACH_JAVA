package com.cuahangbansach.cuahangbansach_java.Controller;

import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Model.RawPassword;
import com.cuahangbansach.cuahangbansach_java.Service.PasswordResetService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

/** Quên mật khẩu, dùng chung cho khách (Guest) và nhân viên (Admin). */
@Controller
@RequestMapping("/Identity/{area:Guest|Admin}")
public class PasswordResetController {
    @Autowired
    private PasswordResetService passwordResetService;

    @GetMapping("/ForgotPassword")
    public String forgotForm(@PathVariable String area, Model model) {
        model.addAttribute("area", area);
        return "/Identity/ForgotPassword";
    }

    @PostMapping("/ForgotPassword")
    public String forgot(@PathVariable String area, @RequestParam String tendangnhap, RedirectAttributes redirect) {
        passwordResetService.sendLink(area, tendangnhap);
        redirect.addFlashAttribute("noticeMessage",
                "Nếu tài khoản tồn tại và có email, liên kết đặt lại mật khẩu đã được gửi. Hãy kiểm tra cả thư mục Spam.");
        return "redirect:/Identity/" + area + "/ForgotPassword";
    }

    @GetMapping("/ResetPassword")
    public String resetForm(@PathVariable String area, @RequestParam(required = false) String token, Model model,
                            HttpServletResponse response, RedirectAttributes redirect) {
        if (!passwordResetService.isValid(area, token)) return invalidLink(area, redirect);
        model.addAttribute("user", new KHACH());
        return resetView(area, token, model, response);
    }

    // KHACH ở đây chỉ dùng làm form nhập mật khẩu; quy tắc mật khẩu của nhân viên giống hệt
    @PostMapping("/ResetPassword")
    public String reset(@PathVariable String area, @Validated(RawPassword.class) @ModelAttribute("user") KHACH form,
                        BindingResult bindingResult, @RequestParam String token, Model model,
                        HttpServletResponse response, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) return resetView(area, token, model, response);
        if (!Objects.equals(form.getMatkhau(), form.getRetypedpass())) {
            model.addAttribute("errorMessage", "Mật khẩu nhập lại không khớp");
            return resetView(area, token, model, response);
        }
        if (!passwordResetService.resetPassword(area, token, form.getMatkhau())) return invalidLink(area, redirect);

        redirect.addFlashAttribute("noticeMessage", "Đã đặt lại mật khẩu. Hãy đăng nhập bằng mật khẩu mới.");
        return "redirect:/Identity/" + area + "/Login";
    }

    private static String resetView(String area, String token, Model model, HttpServletResponse response) {
        // Không để lộ token qua Referer hoặc bộ nhớ đệm
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Cache-Control", "no-store");
        model.addAttribute("area", area);
        model.addAttribute("token", token);
        return "/Identity/ResetPassword";
    }

    private static String invalidLink(String area, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", "Liên kết không hợp lệ, đã hết hạn hoặc đã được dùng. Hãy yêu cầu liên kết mới.");
        return "redirect:/Identity/" + area + "/ForgotPassword";
    }
}
