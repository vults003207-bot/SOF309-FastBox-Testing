package com.fastbox.controller;

import com.fastbox.dao.UserDAO;
import com.fastbox.model.User;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Y1: Đăng nhập. */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = currentUser(req);
        if (u != null) {
            redirect(req, resp, homeOf(u));
            return;
        }
        render(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = Validator.trim(req.getParameter("username"));
        String password = req.getParameter("password");
        req.setAttribute("username", username);

        if (username.isEmpty() || Validator.isBlank(password)) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            render(req, resp, "login.jsp");
            return;
        }
        try {
            User u = userDAO.login(username, password);
            if (u == null) {
                req.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu, hoặc tài khoản đã bị khóa.");
                render(req, resp, "login.jsp");
                return;
            }
            req.getSession().invalidate();
            req.getSession(true).setAttribute("user", u);
            redirect(req, resp, homeOf(u));
        } catch (SQLException e) {
            req.setAttribute("error", "Không kết nối được CSDL: " + e.getMessage());
            render(req, resp, "login.jsp");
        }
    }
}
