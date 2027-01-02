package com.cuahangbansach.cuahangbansach_java.Service;

import com.cuahangbansach.cuahangbansach_java.Exception.ForbiddenException;
import com.cuahangbansach.cuahangbansach_java.Model.KHACH;
import com.cuahangbansach.cuahangbansach_java.Model.NHANVIEN;
import com.cuahangbansach.cuahangbansach_java.Model.PHIEUMUAHANG;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** Kiểm tra quyền của người đang đăng nhập (khách hoặc nhân viên) dựa trên phiên. */
@Service
public class AccessService {
    public static final String ADMIN = "CV01";
    public static final String BOOK_MANAGER = "CV02";
    public static final String ORDER_MANAGER = "CV03";

    private static final String DENIED = "Bạn không có quyền truy cập";

    @Autowired
    private HttpSession httpSession;

    @Autowired
    private StaffIdentityService staffIdentityService;

    public boolean isLoggedIn() {
        return httpSession.getAttribute("guest") != null || httpSession.getAttribute("nv") != null;
    }

    /** Nhân viên có chức vụ này; Admin luôn có mọi quyền. */
    public boolean hasRole(String role) {
        NHANVIEN nv = (NHANVIEN) httpSession.getAttribute("nv");
        return nv != null && staffIdentityService.CheckPermit(nv.getManhanvien(), role);
    }

    public boolean isGuest(String makhachhang) {
        KHACH guest = (KHACH) httpSession.getAttribute("guest");
        return guest != null && guest.getMakhachhang().equals(makhachhang);
    }

    public void requireGuestOrRole(String makhachhang, String role) {
        if (!isGuest(makhachhang) && !hasRole(role)) throw new ForbiddenException(DENIED);
    }

    public void requireStaffOrRole(String manhanvien, String role) {
        NHANVIEN nv = (NHANVIEN) httpSession.getAttribute("nv");
        boolean self = nv != null && nv.getManhanvien().equals(manhanvien);
        if (!self && !hasRole(role)) throw new ForbiddenException(DENIED);
    }

    /** Chủ đơn hàng hoặc nhân viên quản lý đơn hàng. Đơn không tồn tại cũng bị từ chối như nhau. */
    public void requireOrderAccess(PHIEUMUAHANG order) {
        String owner = order == null || order.getKhach() == null ? null : order.getKhach().getMakhachhang();
        requireGuestOrRole(owner, ORDER_MANAGER);
    }
}
