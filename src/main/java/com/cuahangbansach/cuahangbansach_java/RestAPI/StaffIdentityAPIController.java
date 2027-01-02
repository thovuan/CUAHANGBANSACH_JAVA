package com.cuahangbansach.cuahangbansach_java.RestAPI;

import com.cuahangbansach.cuahangbansach_java.Exception.AllExceptionHandler;
import com.cuahangbansach.cuahangbansach_java.Exception.ResourceNotFoundException;
import com.cuahangbansach.cuahangbansach_java.Exception.UserPassNotFoundException;
import com.cuahangbansach.cuahangbansach_java.Model.NHANVIEN;
import com.cuahangbansach.cuahangbansach_java.Model.RawPassword;
import com.cuahangbansach.cuahangbansach_java.Service.AccessService;
import com.cuahangbansach.cuahangbansach_java.Service.PasswordService;
import com.cuahangbansach.cuahangbansach_java.Service.StaffIdentitySendMailService;
import com.cuahangbansach.cuahangbansach_java.Service.StaffIdentityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Objects;

@RestController
@RequestMapping("/api/Staff")
public class StaffIdentityAPIController {
    @Autowired
    private StaffIdentityService staffIdentityService;

    @Autowired
    private AccessService accessService;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private StaffIdentitySendMailService staffIdentitySendMailService;

    @PostMapping
    public ResponseEntity<NHANVIEN> NewStaff(@RequestBody @Validated(RawPassword.class) NHANVIEN nhanvien) {
        return ResponseEntity.ok(staffIdentityService.Add(nhanvien));
    }

    @PostMapping("/Login")
    public ResponseEntity<NHANVIEN> Login(@RequestBody @Valid NHANVIEN nhanvien, HttpServletRequest request) {
        NHANVIEN nv = staffIdentityService.FindByUserName(nhanvien.getTendangnhap());
        if (nv != null) {
            if (passwordService.matches(nhanvien.getMatkhau(), nv.getMatkhau())) {
                // Mở phiên đăng nhập để gọi được các API cần quyền
                request.getSession();
                request.changeSessionId();
                request.getSession().setAttribute("nv", nv);
                return ResponseEntity.ok(nv);
            }
            else throw new UserPassNotFoundException("User or Password isn't correct");
        }
        else throw new UserPassNotFoundException("User or Password isn't correct");
        //return ResponseEntity.badRequest().body(null);
    }

    @PostMapping("/Changepass")
    public ResponseEntity<String> ChangePassword(@RequestBody @Validated(RawPassword.class) NHANVIEN nhanvien) {
        NHANVIEN nv = staffIdentityService.FindByUserName(nhanvien.getTendangnhap());
        if (nv != null && passwordService.matches(nhanvien.getOldpass(), nv.getMatkhau())) {
            if (Objects.equals(nhanvien.getRetypedpass(), nhanvien.getMatkhau())) {
                nv.setMatkhau(passwordService.hash(nhanvien.getMatkhau()));

                try {
                    staffIdentityService.Update(nv);
                    return ResponseEntity.ok("Change Password 完了");

                } catch (Exception ex){
                    return ResponseEntity.badRequest().body(ex.toString());
                }

            }
            else throw new UserPassNotFoundException("mật khẩu nhap lai khong trung khop");
        }
        else throw new UserPassNotFoundException("Tài khoản hoặc mật khẩu hiện tại không đúng");
    }

    @PostMapping("/Register")
    public ResponseEntity<String> Register(@RequestBody @Validated(RawPassword.class) NHANVIEN nhanvien) {
                try {
                    staffIdentityService.Add(nhanvien);
                    staffIdentitySendMailService.Register_ChangePassComplete(nhanvien.getEmail(), "Register Complete", nhanvien, "Identity/Admin/RegisterComplete");
                    return ResponseEntity.ok("Add Staff User 完了");

                } catch (Exception ex){
                    return ResponseEntity.badRequest().body("Loi khi them/ sua/ xoa: \n" + ex.toString());
                }

//          staffIdentityService.Add(nhanvien);
//            return ResponseEntity.ok("New User 完了");
    }

    @PostMapping("/ChangeInformation/{id}")
    public ResponseEntity<String> ChangeInformation(@PathVariable String id, @RequestBody @Valid NHANVIEN nhanvien) {
        NHANVIEN nv = staffIdentityService.FindByUserName(nhanvien.getTendangnhap());
        if (nv != null) {
            accessService.requireStaffOrRole(nv.getManhanvien(), AccessService.ADMIN);
            nv.setTennhanvien(nhanvien.getTennhanvien());

            staffIdentityService.Update(nv);
            return ResponseEntity.ok("Update Information 完了");
        }
        else throw new ResourceNotFoundException("Nhan vien not found: " + nhanvien.getTendangnhap());

    }

    @GetMapping("/SI/{tendangnhap}")
    public ResponseEntity<NHANVIEN> StaffInformation(@PathVariable String tendangnhap) {
        NHANVIEN nv = staffIdentityService.FindByUserName(tendangnhap);
        if (nv!=null) {
            accessService.requireStaffOrRole(nv.getManhanvien(), AccessService.ADMIN);
            return ResponseEntity.ok(nv);
        } return ResponseEntity.badRequest().body(null);
    }
}
