package com.cuahangbansach.cuahangbansach_java.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.springframework.lang.NonNull;

import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "KHACH")
public class KHACH {
    @Id
    @Column(name = "makhachhang")
    private String makhachhang;

    @NonNull()
    @Column(name = "tenkhachhang")
    private String tenkhachhang;

    @Column(name = "diachi")
    private String diachi;

    @Column(name = "sdt")
    @Size(min = 10, max = 11, message = "The phone number is only 10 - 11 numbers")
    private String sdt;

    @Email(message = "Invalid Email")
    @Column(name = "email")
    private String email;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "tendangnhap")
    private String tendangnhap;

    @Column(name = "matkhau")
    @Size(min = 8, max = 20, message = "MK từ 8 -20 kí tự", groups = RawPassword.class)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$", message = "Password phải chứa ít nhất 1 kí tự viết hoa, thường và kí tự đặc biệt", groups = RawPassword.class)
    @NotBlank(message = "Chưa nhập mật khẩu", groups = RawPassword.class)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String matkhau;

    // Mã định danh (sub) của tài khoản Google đã liên kết, null nếu chưa liên kết
    @JsonIgnore
    @Column(name = "googleid", unique = true)
    private String googleid;

    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String retypedpass;

    // Mật khẩu hiện tại, dùng khi đổi mật khẩu
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String oldpass;

    @OneToMany(mappedBy = "makhachhang", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    //@Transient
    @JsonIgnore
    private List<Blog> blogs;

}
