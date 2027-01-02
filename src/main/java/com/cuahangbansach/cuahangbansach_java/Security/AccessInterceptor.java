package com.cuahangbansach.cuahangbansach_java.Security;

import com.cuahangbansach.cuahangbansach_java.Service.AccessService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.Set;

/**
 * Chặn API và trang quản trị. API mới mặc định chỉ dành cho Admin;
 * muốn mở thì thêm vào PUBLIC_API hoặc OWNER_API bên dưới.
 */
@Component
public class AccessInterceptor implements HandlerInterceptor {
    public static final String[] PATHS = {
            "/api/**", "/QLSACH/**", "/QLTHELOAI/**", "/QLNXB/**", "/QLDONHANG/**", "/QLTK/**", "/Revenue/**"
    };

    // Ai cũng gọi được
    private static final Set<String> PUBLIC_API = Set.of(
            "POST /api/Guest/Login",
            "POST /api/Guest/Login2",
            "POST /api/Guest/ChangePass",
            "PUT /api/Guest/NewUser",
            "POST /api/Staff/Login",
            "POST /api/Staff/Changepass",
            "GET /api/tracking");

    // Cần đăng nhập; controller tự kiểm tra dữ liệu có thuộc về người gọi không
    private static final Set<String> OWNER_API = Set.of(
            "GET /api/Guest/GI/{tendangnhap}",
            "POST /api/Guest/UpdateInformation",
            "GET /api/Staff/SI/{tendangnhap}",
            "POST /api/Staff/ChangeInformation/{id}",
            "GET /api/qldonhang/{id}",
            "GET /api/qldonhang/madakakuninkganai/{id}",
            "GET /api/qldonhang/finddh/{id}",
            "POST /api/qldonhang/addcart/{id}",
            "POST /api/qldonhang/ShoppingCart/Confirm",
            "PUT /api/v1/QLSACH/Buy");

    @Autowired
    private AccessService accessService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String method = "HEAD".equals(request.getMethod()) ? "GET" : request.getMethod();
        if ("OPTIONS".equals(method)) return true;

        // Dùng mẫu đường dẫn mà Spring đã khớp, không tự phân tích URL
        String path = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        if (isAllowed(method, path)) return true;

        if (request.getRequestURI().startsWith(request.getContextPath() + "/api")) {
            boolean loggedIn = accessService.isLoggedIn();
            response.setStatus(loggedIn ? HttpServletResponse.SC_FORBIDDEN : HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(loggedIn ? "Bạn không có quyền truy cập" : "Bạn chưa đăng nhập");
        } else {
            response.sendRedirect(request.getContextPath() + "/Error/ErrorMe?mess=Permission%20denied");
        }
        return false;
    }

    private boolean isAllowed(String method, String path) {
        String endpoint = method + " " + path;
        if (PUBLIC_API.contains(endpoint)) return true;
        if (OWNER_API.contains(endpoint)) return accessService.isLoggedIn();

        // Danh mục sách, thể loại, nhà xuất bản: ai cũng xem được, chỉ quản lý sách được sửa
        if (path.startsWith("/api/v1/")) return "GET".equals(method) || accessService.hasRole(AccessService.BOOK_MANAGER);
        if (path.startsWith("/QLSACH/") || path.startsWith("/QLTHELOAI/") || path.startsWith("/QLNXB/")) {
            return accessService.hasRole(AccessService.BOOK_MANAGER);
        }
        if (path.startsWith("/api/qldonhang") || path.startsWith("/api/rs") || path.startsWith("/QLDONHANG/")) {
            return accessService.hasRole(AccessService.ORDER_MANAGER);
        }
        if (path.startsWith("/Revenue/")) {
            return accessService.hasRole(AccessService.BOOK_MANAGER) || accessService.hasRole(AccessService.ORDER_MANAGER);
        }
        return accessService.hasRole(AccessService.ADMIN);
    }
}
