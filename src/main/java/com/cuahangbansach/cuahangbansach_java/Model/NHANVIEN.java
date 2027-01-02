package com.cuahangbansach.cuahangbansach_java.Model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@Table (name="NHANVIEN")
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "manhanvien")
public class NHANVIEN {

    @Id
    @Column (name = "manhanvien")
    private String manhanvien;

    @Column (name="tennhanvien")
    private String tennhanvien;

    @Column(name = "tendangnhap")
    private String tendangnhap;

    @Size(min = 8, max = 20, message = "MK từ 8 -20 kí tự", groups = RawPassword.class)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$", message = "Password không đúng định dạng", groups = RawPassword.class)
    @Column(name = "matkhau")
    @NotBlank(message = "Chưa nhập mật khẩu", groups = RawPassword.class)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String matkhau;

    @Column
    @Email(message = "Email invalid")
    private String email;

    @Column
    private String avatar;

    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String retypedpass;

    // Mật khẩu hiện tại, dùng khi đổi mật khẩu
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String oldpass;

    @OneToMany(mappedBy = "manhanvien", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<CHITIETCHUCVU> chucVuDetails;
}
