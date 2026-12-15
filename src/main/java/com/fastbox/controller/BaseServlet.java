package com.fastbox.controller;

import com.fastbox.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Các hàm dùng chung cho mọi Servlet. */
public abstract class BaseServlet extends HttpServlet {

    protected static final String VIEW = "/WEB-INF/views/";

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW + view).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Thông báo hiển thị một lần ở lần tải trang kế tiếp. */
    protected void flash(HttpServletRequest req, String msg) {
        req.getSession().setAttribute("flash", msg);
    }

    protected void flashError(HttpServletRequest req, String msg) {
        req.getSession().setAttribute("flashError", msg);
    }

    protected User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("user");
    }

    protected int intParam(HttpServletRequest req, String name, int def) {
        try {
            return Integer.parseInt(req.getParameter(name).trim());
        } catch (Exception e) {
            return def;
        }
    }

    /** Trang mặc định theo vai trò sau khi đăng nhập. */
    protected String homeOf(User u) {
        if (u == null) return "/login";
        switch (u.getRole()) {
            case "ADMIN": return "/admin/monan";
            case "ORDER": return "/order";
            case "CHUANBI": return "/chuanbi";
            default: return "/login";
        }
    }
}
