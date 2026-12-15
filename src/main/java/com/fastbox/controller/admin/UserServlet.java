package com.fastbox.controller.admin;

import com.fastbox.controller.BaseServlet;
import com.fastbox.dao.UserDAO;
import com.fastbox.model.User;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Admin – Quản lý nhân viên (CRUD, xóa = khóa tài khoản). */
@WebServlet("/admin/nhanvien")
public class UserServlet extends BaseServlet {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int edit = intParam(req, "edit", 0);
            if (edit > 0) {
                req.setAttribute("form", dao.findById(edit));
            }
            show(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String q = Validator.trim(req.getParameter("q"));
        req.setAttribute("q", q);
        req.setAttribute("list", dao.findAll(q));
        req.setAttribute("active", "nhanvien");
        render(req, resp, "admin/nhanvien.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Validator.trim(req.getParameter("action"));
        int id = intParam(req, "userId", 0);
        try {
            if ("lock".equals(action) || "unlock".equals(action)) {
                if (id == currentUser(req).getUserId()) {
                    flashError(req, "Không thể khóa tài khoản đang đăng nhập.");
                } else {
                    dao.setStatus(id, "unlock".equals(action));
                    flash(req, "lock".equals(action) ? "Đã khóa tài khoản." : "Đã mở khóa tài khoản.");
                }
                redirect(req, resp, "/admin/nhanvien");
                return;
            }

            User u = new User();
            u.setUserId(id);
            u.setFullName(Validator.trim(req.getParameter("fullName")));
            u.setUsername(Validator.trim(req.getParameter("username")));
            u.setPhoneNumber(Validator.trim(req.getParameter("phoneNumber")));
            u.setRole(Validator.trim(req.getParameter("role")));
            String password = req.getParameter("password");

            List<String> errors = new ArrayList<>();
            if (u.getFullName().isEmpty() || u.getFullName().length() > 100) errors.add("Họ tên không được trống, tối đa 100 ký tự.");
            if (!Validator.isUsername(u.getUsername())) errors.add("Tên đăng nhập 3–50 ký tự, chỉ gồm chữ không dấu, số, dấu gạch dưới.");
            else if (dao.existsUsername(u.getUsername(), id)) errors.add("Tên đăng nhập đã tồn tại.");
            if (id == 0 && (password == null || password.length() < 6)) errors.add("Mật khẩu tối thiểu 6 ký tự.");
            if (id != 0 && password != null && !password.isEmpty() && password.length() < 6) errors.add("Mật khẩu mới tối thiểu 6 ký tự.");
            if (!u.getPhoneNumber().isEmpty() && !Validator.isPhone(u.getPhoneNumber())) errors.add("Số điện thoại phải bắt đầu bằng 0, gồm 10–11 chữ số.");
            if (!List.of("ADMIN", "ORDER", "CHUANBI").contains(u.getRole())) errors.add("Vai trò không hợp lệ.");
            if (id != 0 && id == currentUser(req).getUserId() && !"ADMIN".equals(u.getRole())) errors.add("Không thể tự bỏ quyền Admin của tài khoản đang đăng nhập.");

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("form", u);
                show(req, resp);
                return;
            }
            if (u.getPhoneNumber().isEmpty()) {
                u.setPhoneNumber(null);
            }
            if (id == 0) {
                dao.insert(u, password);
                flash(req, "Đã thêm nhân viên " + u.getFullName() + ".");
            } else {
                dao.update(u, password);
                flash(req, "Đã cập nhật nhân viên " + u.getFullName() + ".");
            }
            redirect(req, resp, "/admin/nhanvien");
        } catch (SQLException e) {
            flashError(req, "Lỗi CSDL: " + e.getMessage());
            redirect(req, resp, "/admin/nhanvien");
        }
    }
}
