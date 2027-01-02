package com.cuahangbansach.cuahangbansach_java.Controller;

import com.cuahangbansach.cuahangbansach_java.Exception.UserPassExistedException;
import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Model.RawPassword;
import com.cuahangbansach.cuahangbansach_java.Service.EmailSenderService;
import com.cuahangbansach.cuahangbansach_java.Service.GoogleLoginService;
import com.cuahangbansach.cuahangbansach_java.Service.GuestIdentitySendMailService;
import com.cuahangbansach.cuahangbansach_java.Service.GuestIdentityService;
import com.cuahangbansach.cuahangbansach_java.Service.PasswordService;
import com.cuahangbansach.cuahangbansach_java.Service.QLKHACHService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Objects;

@Controller
public class GuestIdentityController {

    @Autowired
    private GuestIdentityService guestIdentityService;

    @Autowired
    private EmailSenderService emailSenderService;

    @Autowired
    private GuestIdentitySendMailService guestIdentitySendMailService;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private QLKHACHService qlkhachService;

    @Autowired
    private HttpSession httpSession;

    @GetMapping("/Identity/Guest/Login")
    public String Login_Page(Model model) {
        model.addAttribute("user", new KHACH());
        return "/Identity/Guest/Login";
    }

    @PostMapping("/Identity/Guest/Login")
    public String Login(Model model,@RequestBody @Valid @ModelAttribute("user") KHACH khach) {

//        if (bindingResult.hasErrors()) {
//            return "/Identity/Guest/Login";
//        }

        KHACH guest = guestIdentityService.FindByGuest(khach.getTendangnhap());
        if (guest != null) {
            if (passwordService.matches(khach.getMatkhau(), guest.getMatkhau())) {
                //emailSenderService.sendmail(guest.getEmail(), "Login Successfully", "ログイン完了");
                httpSession.setAttribute("guest", guest);

                return "redirect:/Home/index";
            }
            //else throw new RuntimeException("Tai khoan hoac mat khau khong dung");
            else {
                model.addAttribute("errorMessage", "Tai khoan hoac mat khau khong dung");
                return "/Identity/Guest/Login";
            }

        }
        //else throw new RuntimeException("Tai khoan hoac mat khau khong dung");
        else {
            model.addAttribute("errorMessage", "Tai khoan hoac mat khau khong dung");
            return "/Identity/Guest/Login";
        }

        //return "redirect:/Home/Index";
    }

    @GetMapping("/Identity/Guest/ChangePassword")
    public String ChangePassword(Model model) {
        model.addAttribute("user", new KHACH());
        return "/Identity/Guest/ChangePassword";
    }

    @PostMapping("/Identity/Guest/ChangePassword")
    public String ChangePassword(Model model,@RequestBody @Validated(RawPassword.class) @ModelAttribute("user") KHACH khach, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "/Identity/Guest/ChangePassword";
        }

        KHACH guest = guestIdentityService.FindByGuest(khach.getTendangnhap());
        if (guest != null && passwordService.matches(khach.getOldpass(), guest.getMatkhau())) {
            if (Objects.equals(khach.getMatkhau(), khach.getRetypedpass())) {
                guest.setMatkhau(passwordService.hash(khach.getMatkhau()));
                try {
                    guestIdentityService.Save(guest);
                    guestIdentitySendMailService.Register_ChangePassComplete(guest.getEmail(), "Thông báo đã đổi mật khẩu thành công", guest, "Identity/Guest/ChangePasswordComplete");
                    return "redirect:/Home/index";
                } catch (Exception ex) {
                    model.addAttribute("errorMessage", "Error: " + ex.getMessage());
                    return "/Identity/Guest/ChangePassword";
                }
            }
            //else throw new RuntimeException("Mat khau nhap lai khong dung");
            else {
                model.addAttribute("errorMessage", "Mật Khẩu Nhap Lại Không đúng");
                return "/Identity/Guest/ChangePassword";
            }

        }
        //else throw new RuntimeException("Tai khoan khong trung khop");
        else {
            model.addAttribute("errorMessage", "Tài khoản hoặc mật khẩu hiện tại không đúng");
            return "/Identity/Guest/ChangePassword";
        }
    }

    @GetMapping("/Identity/Guest/NewUser")
    public String NewUserForm(Model model) {
        model.addAttribute("user", new KHACH());
        return "/Identity/Guest/NewUser";
    }
    @PostMapping("/Identity/Guest/Register")
    public String Register (Model model,@RequestBody @Validated(RawPassword.class) @ModelAttribute("user") KHACH khach, BindingResult bindingResult, @RequestParam("image") MultipartFile multipartFile) {

        if (bindingResult.hasErrors()) {
            return "/Identity/Guest/NewUser";
        }

        //tim kiem ten tai khoan
        KHACH guest = guestIdentityService.FindByGuest(khach.getTendangnhap());
        if (guest == null) {
            LocalDateTime dt = LocalDateTime.now();
            KHACH kyaku = new KHACH();
            kyaku.setMakhachhang("KH" + dt.getYear() + dt.getMonthValue() + dt.getDayOfMonth() + dt.getHour() + dt.getMinute() + dt.getSecond());
            kyaku.setTenkhachhang(khach.getTenkhachhang());
            kyaku.setTendangnhap(khach.getTendangnhap());
            kyaku.setMatkhau(passwordService.hash(khach.getMatkhau()));
            kyaku.setDiachi(khach.getDiachi());
            kyaku.setSdt(khach.getSdt());
            kyaku.setEmail(khach.getEmail());

            //them anh
            String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
            //System.out.println(fileName);
            kyaku.setAvatar(fileName);

            try {
                KHACH saveguest = guestIdentityService.Save(kyaku);

                //cap nhat anh vao
                String uploadDir = "./src/main/resources/static/GuestAvatar/" + saveguest.getMakhachhang();
                Path uploadPath =  Paths.get(uploadDir);
                if (!fileName.isEmpty() && !Files.exists(uploadPath)) Files.createDirectories(uploadPath);

                try (InputStream inputStream = multipartFile.getInputStream()){
                    Path filePath = uploadPath.resolve(fileName);
                    System.out.println(filePath.toFile().getAbsolutePath());
                    if (!fileName.isEmpty()) Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);


                } catch (IOException ex) {
                    model.addAttribute("errorMessage", "Lỗi thêm ảnh đại diện");
                    return "/Identity/Guest/NewUser";
                }
                guestIdentitySendMailService.Register_ChangePassComplete(khach.getEmail(), "Register Complete", khach, "Identity/Guest/RegisterComplete");
                return "redirect:/Home/index";
            } catch (Exception ex) {
                model.addAttribute("errorMessage", "Lỗi thêm người dùng \n" + ex.toString());
                return "/Identity/Guest/NewUser";
            }
        }
        model.addAttribute("errorMessage", "Tai khoan hoac mat khau ton tai");
        return "/Identity/Guest/NewUser";
        //else throw new RuntimeException("Tai khoan hoac mat khau ton tai");

    }

    @PostMapping("/Identity/Guest/UploadAvatar")
    public String UploadAvatar(Model model, @RequestParam("image")MultipartFile multipartFile) {
        // Đọc lại từ database để không ghi đè mật khẩu mới bằng bản cũ trong phiên
        KHACH guest = currentGuest();
        if (guest == null) return "redirect:/Identity/Guest/Login";

        String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
        //System.out.println(fileName);
        guest.setAvatar(fileName);
            try {

                KHACH saveguest = guestIdentityService.Save(guest);
                httpSession.setAttribute("guest", saveguest);

                String uploadDir = "./src/main/resources/static/GuestAvatar/" + saveguest.getMakhachhang();
                Path uploadPath =  Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

                try (InputStream inputStream = multipartFile.getInputStream()){
                    //cap nhat anh vao

                    Path filePath = uploadPath.resolve(fileName);
                    System.out.println(filePath.toFile().getAbsolutePath());
                    Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

                    return "redirect:/Identity/Guest/GuestInformation";
                } catch (IOException ex) {
                    model.addAttribute("errorMessage", "Lỗi thêm ảnh đại diện");
                    return "/Identity/Guest/Information";
                }

            } catch (Exception ex) {
                model.addAttribute("errorMessage", "Lỗi thêm ảnh đại diện");
                return "/Identity/Guest/Information";
            }


    }

    @GetMapping("/Identity/Guest/Logout")
    public String Logout (Model model) {
        httpSession.removeAttribute("guest");
        httpSession.removeAttribute("donhang");
        return "redirect:/Home/index";
    }

    @GetMapping("/Identity/Guest/GuestInformation")
    public String GuestInfomationForm(Model model){

        KHACH guest = (KHACH) httpSession.getAttribute("guest");

            model.addAttribute("guest", guest);
            return "/Identity/Guest/Information";

        //return ResponseEntity.badRequest().body(null);

        //return "/Identity/Guest/Information";
    }

    // Lấy khách từ phiên đăng nhập, vì tài khoản Google không có tên đăng nhập
    private KHACH currentGuest() {
        KHACH guest = (KHACH) httpSession.getAttribute("guest");
        return guest == null ? null : qlkhachService.getKhachById(guest.getMakhachhang());
    }

    @GetMapping("/Identity/Guest/UpdateInformation")
    public String UpdateInformationForm(Model model) {
        KHACH guest = currentGuest();
        if (guest == null) {
            return "redirect:/Identity/Guest/Login";
        }
        KHACH form = new KHACH();
        form.setTenkhachhang(guest.getTenkhachhang());
        form.setEmail(guest.getEmail());
        // Không điền sẵn giá trị tạm để khách nhập thông tin thật
        if (!GoogleLoginService.TEMP_PHONE.equals(guest.getSdt())) form.setSdt(guest.getSdt());
        if (!GoogleLoginService.TEMP_ADDRESS.equals(guest.getDiachi())) form.setDiachi(guest.getDiachi());
        model.addAttribute("user", form);
        return "/Identity/Guest/UpdateInformation";
    }

    @PostMapping("/Identity/Guest/UpdateInformation")
    public String UpdateInformation(Model model,@RequestBody @Valid @ModelAttribute("user")  KHACH khach, BindingResult bindingResult, @RequestParam("image") MultipartFile multipartFile) {
        if (bindingResult.hasErrors()) {
            return "/Identity/Guest/UpdateInformation";
        }

        KHACH guest = currentGuest();
        if (guest != null) {
            guest.setTenkhachhang(khach.getTenkhachhang());
            //guest.setMatkhau(khach.getMatkhau());
            guest.setSdt(khach.getSdt());
            guest.setEmail(khach.getEmail());
            guest.setDiachi(khach.getDiachi());

            //them anh
            String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
            //System.out.println(fileName);
            if (!fileName.isEmpty()) guest.setAvatar(fileName);


            try {
                KHACH saveguest = guestIdentityService.Save(guest);
                httpSession.setAttribute("guest", saveguest);

                //cap nhat anh vao
                String uploadDir = "./src/main/resources/static/GuestAvatar/" + saveguest.getMakhachhang();
                Path uploadPath =  Paths.get(uploadDir);
                if (!fileName.isEmpty() && !Files.exists(uploadPath)) Files.createDirectories(uploadPath);

                try (InputStream inputStream = multipartFile.getInputStream()){
                    Path filePath = uploadPath.resolve(fileName);
                    System.out.println(filePath.toFile().getAbsolutePath());
                    if (!fileName.isEmpty()) Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);


                } catch (IOException ex) {
                    //return "redirect:/Error/ErrorMe?mess=" + "Lỗi không tìm thấy";
                    model.addAttribute("errorMessage", "Lỗi thêm ảnh đại diện");
                    return "/Identity/Guest/UpdateInformation";
                }

                guestIdentitySendMailService.Register_ChangePassComplete(guest.getEmail(), "Update Information Complete", khach, "Identity/Guest/ChangeInformationComplete");
                return "redirect:/Identity/Guest/GuestInformation";
            } catch (Exception ex) {
                model.addAttribute("errorMessage", "Lỗi cập nhật thông tin người dùng \n" + ex.toString());
                return "/Identity/Guest/UpdateInformation";
            }
        } //else throw new UserPassExistedException("Account not Found!!!");
        model.addAttribute("errorMessage", "Tai khoan hoac mat khau không tìm thấy");
        return "/Identity/Guest/UpdateInformation";
    }

}
