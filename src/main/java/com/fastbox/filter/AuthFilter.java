package com.fastbox.filter;

import com.fastbox.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Phân quyền (Y2): chưa đăng nhập -> về trang login;
 * sai vai trò -> báo lỗi 403.
 *   /admin/*  : ADMIN
 *   /order    : ORDER (Admin cũng được vào để kiểm tra)
 *   /chuanbi  : CHUANBI (Admin cũng được vào)
 */
@WebFilter(urlPatterns = {"/admin/*", "/order", "/chuanbi"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        String role = user.getRole();
        boolean allowed;
        if (path.startsWith("/admin")) {
            allowed = "ADMIN".equals(role);
        } else if (path.startsWith("/order")) {
            allowed = "ORDER".equals(role) || "ADMIN".equals(role);
        } else if (path.startsWith("/chuanbi")) {
            allowed = "CHUANBI".equals(role) || "ADMIN".equals(role);
        } else {
            allowed = true;
        }

        if (!allowed) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang này");
            return;
        }
        chain.doFilter(request, response);
    }
}
