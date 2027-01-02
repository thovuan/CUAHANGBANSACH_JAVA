package com.cuahangbansach.cuahangbansach_java.Model;

import jakarta.validation.groups.Default;

/**
 * Nhóm kiểm tra dùng khi người dùng đặt mật khẩu mới (đăng ký, đổi mật khẩu).
 * Không chạy khi lưu xuống database, vì lúc đó matkhau đã là chuỗi băm.
 */
public interface RawPassword extends Default {
}
