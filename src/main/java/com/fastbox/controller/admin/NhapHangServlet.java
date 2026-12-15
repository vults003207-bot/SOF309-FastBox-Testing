package com.fastbox.controller.admin;

import com.fastbox.controller.BaseServlet;
import com.fastbox.dao.MonAnDAO;
import com.fastbox.dao.PhieuNhapDAO;
import com.fastbox.model.ChiTietPhieuNhap;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Admin – Quản lý nhập hàng (đặt món ăn về): tạo, xem, sửa thông tin, xóa phiếu nhập. */
@WebServlet("/admin/nhaphang")
public class NhapHangServlet extends BaseServlet {

    private final PhieuNhapDAO dao = new PhieuNhapDAO();
    private final MonAnDAO monAnDAO = new MonAnDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int id = intParam(req, "id", 0);
            if (id > 0) {
                req.setAttribute("phieu", dao.findById(id));
            }
            show(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        req.setAttribute("list", dao.findAll());
        req.setAttribute("monList", monAnDAO.search("", "", false));
        req.setAttribute("sapHet", monAnDAO.findSapHet(5));
        req.setAttribute("homNay", LocalDate.now().toString());
        req.setAttribute("active", "nhaphang");
        render(req, resp, "admin/nhaphang.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Validator.trim(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                int id = intParam(req, "maPN", 0);
                try {
                    dao.delete(id);
                    flash(req, "Đã xóa phiếu nhập #" + id + " và trừ lại tồn kho.");
                } catch (SQLException e) {
                    flashError(req, e.getMessage());
                }
                redirect(req, resp, "/admin/nhaphang");
                return;
            }

            String ncc = Validator.trim(req.getParameter("nhaCungCap"));
            LocalDate ngay = Validator.toDate(req.getParameter("ngayNhap"));
            String ghiChu = Validator.trim(req.getParameter("ghiChu"));
            List<String> errors = new ArrayList<>();
            if (ncc.isEmpty() || ncc.length() > 100) errors.add("Nhà cung cấp không được trống, tối đa 100 ký tự.");
            if (ngay == null) errors.add("Ngày nhập không hợp lệ.");
            else if (ngay.isAfter(LocalDate.now())) errors.add("Ngày nhập không được sau ngày hôm nay.");
            if (ghiChu.length() > 200) errors.add("Ghi chú tối đa 200 ký tự.");

            if ("update".equals(action)) {
                int id = intParam(req, "maPN", 0);
                if (errors.isEmpty()) {
                    dao.updateThongTin(id, ncc, Date.valueOf(ngay), ghiChu);
                    flash(req, "Đã cập nhật phiếu nhập #" + id + ".");
                } else {
                    flashError(req, String.join(" ", errors));
                }
                redirect(req, resp, "/admin/nhaphang?id=" + id);
                return;
            }

            // Tạo phiếu nhập: các dòng mặt hàng gửi lên dạng mảng
            String[] maMon = req.getParameterValues("maMon");
            String[] soLuong = req.getParameterValues("soLuong");
            String[] giaNhap = req.getParameterValues("giaNhap");
            String[] hsd = req.getParameterValues("hanSuDung");
            List<ChiTietPhieuNhap> items = new ArrayList<>();
            Set<Integer> daChon = new HashSet<>();
            int n = maMon == null ? 0 : maMon.length;
            for (int i = 0; i < n; i++) {
                Integer mm = Validator.toInt(maMon[i]);
                if (mm == null || mm <= 0) {
                    continue;   // dòng trống
                }
                int dong = i + 1;
                Integer sl = soLuong != null && i < soLuong.length ? Validator.toInt(soLuong[i]) : null;
                BigDecimal gia = giaNhap != null && i < giaNhap.length ? Validator.toMoney(giaNhap[i]) : null;
                LocalDate han = hsd != null && i < hsd.length ? Validator.toDate(hsd[i]) : null;
                if (!daChon.add(mm)) errors.add("Dòng " + dong + ": món bị chọn trùng.");
                if (sl == null || sl <= 0) errors.add("Dòng " + dong + ": số lượng phải là số nguyên > 0.");
                if (gia == null || gia.signum() < 0) errors.add("Dòng " + dong + ": giá nhập phải là số >= 0.");
                if (han == null) errors.add("Dòng " + dong + ": chưa nhập hạn sử dụng.");
                else if (ngay != null && !han.isAfter(ngay)) errors.add("Dòng " + dong + ": hạn sử dụng phải sau ngày nhập.");
                if (sl != null && sl > 0 && gia != null && han != null) {
                    ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
                    ct.setMaMon(mm);
                    ct.setSoLuong(sl);
                    ct.setGiaNhap(gia);
                    ct.setHanSuDung(Date.valueOf(han));
                    items.add(ct);
                }
            }
            if (n == 0 || daChon.isEmpty()) errors.add("Phiếu nhập phải có ít nhất 1 mặt hàng.");

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("fNhaCungCap", ncc);
                req.setAttribute("fNgayNhap", ngay == null ? "" : ngay.toString());
                req.setAttribute("fGhiChu", ghiChu);
                show(req, resp);
                return;
            }
            int maPN = dao.create(currentUser(req).getUserId(), ncc, Date.valueOf(ngay), ghiChu, items);
            flash(req, "Đã lưu phiếu nhập #" + maPN + ", tồn kho đã được cộng thêm.");
            redirect(req, resp, "/admin/nhaphang");
        } catch (SQLException e) {
            flashError(req, "Lỗi CSDL: " + e.getMessage());
            redirect(req, resp, "/admin/nhaphang");
        }
    }
}
