package com.fastbox.controller.admin;

import com.fastbox.controller.BaseServlet;
import com.fastbox.dao.MonAnDAO;
import com.fastbox.model.MonAn;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Admin – Quản lý món ăn (CRUD). */
@WebServlet("/admin/monan")
public class MonAnServlet extends BaseServlet {

    private final MonAnDAO dao = new MonAnDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int edit = intParam(req, "edit", 0);
            if (edit > 0 && req.getAttribute("form") == null) {
                req.setAttribute("form", dao.findById(edit));
            }
            show(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String q = Validator.trim(req.getParameter("q"));
        String loai = Validator.trim(req.getParameter("loai"));
        req.setAttribute("q", q);
        req.setAttribute("loai", loai);
        req.setAttribute("list", dao.search(q, loai, false));
        req.setAttribute("loaiList", dao.findLoaiMon());
        req.setAttribute("active", "monan");
        render(req, resp, "admin/monan.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Validator.trim(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                int id = intParam(req, "maMon", 0);
                boolean xoaHan = dao.delete(id);
                flash(req, xoaHan ? "Đã xóa món ăn." : "Món đã có trong hóa đơn / phiếu nhập nên được chuyển sang Ngừng bán.");
                redirect(req, resp, "/admin/monan");
                return;
            }

            // Thêm / Sửa
            MonAn m = new MonAn();
            m.setMaMon(intParam(req, "maMon", 0));
            m.setTenMon(Validator.trim(req.getParameter("tenMon")));
            m.setLoaiMon(Validator.trim(req.getParameter("loaiMon")));
            m.setDonViTinh(Validator.trim(req.getParameter("donViTinh")));
            m.setHinhAnh(Validator.trim(req.getParameter("hinhAnh")));
            m.setTrangThai(req.getParameter("trangThai") != null);
            BigDecimal gia = Validator.toMoney(req.getParameter("donGia"));
            m.setDonGia(gia);

            List<String> errors = new ArrayList<>();
            if (m.getTenMon().isEmpty() || m.getTenMon().length() > 100) errors.add("Tên món không được trống, tối đa 100 ký tự.");
            if (m.getLoaiMon().isEmpty() || m.getLoaiMon().length() > 50) errors.add("Loại món không được trống, tối đa 50 ký tự.");
            if (gia == null || gia.signum() < 0) errors.add("Đơn giá phải là số và không âm.");
            if (m.getDonViTinh().isEmpty() || m.getDonViTinh().length() > 20) errors.add("Đơn vị tính không được trống, tối đa 20 ký tự.");
            if (m.getHinhAnh().length() > 255) errors.add("Đường dẫn hình ảnh tối đa 255 ký tự.");

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("form", m);
                show(req, resp);
                return;
            }
            if (m.getMaMon() == 0) {
                dao.insert(m);
                flash(req, "Đã thêm món \"" + m.getTenMon() + "\". Tồn kho sẽ tăng khi nhập hàng.");
            } else {
                dao.update(m);
                flash(req, "Đã cập nhật món \"" + m.getTenMon() + "\".");
            }
            redirect(req, resp, "/admin/monan");
        } catch (SQLException e) {
            flashError(req, "Lỗi CSDL: " + e.getMessage());
            redirect(req, resp, "/admin/monan");
        }
    }
}
