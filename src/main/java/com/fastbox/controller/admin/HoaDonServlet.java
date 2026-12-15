package com.fastbox.controller.admin;

import com.fastbox.controller.BaseServlet;
import com.fastbox.dao.HoaDonDAO;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/** Admin – Quản lý hóa đơn: xem, sửa số bàn, thanh toán, hủy, xóa. */
@WebServlet("/admin/hoadon")
public class HoaDonServlet extends BaseServlet {

    private final HoaDonDAO dao = new HoaDonDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate tu = Validator.toDate(req.getParameter("tuNgay"));
        LocalDate den = Validator.toDate(req.getParameter("denNgay"));
        String trangThai = Validator.trim(req.getParameter("trangThai"));
        String q = Validator.trim(req.getParameter("q"));
        try {
            if (tu != null && den != null && tu.isAfter(den)) {
                req.setAttribute("error", "\"Từ ngày\" phải trước hoặc bằng \"Đến ngày\".");
                tu = null;
                den = null;
            }
            req.setAttribute("list", dao.search(tu == null ? null : Date.valueOf(tu),
                    den == null ? null : Date.valueOf(den), trangThai, q));
            int id = intParam(req, "id", 0);
            if (id > 0) {
                req.setAttribute("chiTiet", dao.findById(id));
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi CSDL: " + e.getMessage());
        }
        req.setAttribute("tuNgay", tu == null ? "" : tu.toString());
        req.setAttribute("denNgay", den == null ? "" : den.toString());
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("q", q);
        req.setAttribute("active", "hoadon");
        render(req, resp, "admin/hoadon.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Validator.trim(req.getParameter("action"));
        int id = intParam(req, "maHD", 0);
        try {
            switch (action) {
                case "pay":
                    if (dao.thanhToan(id)) flash(req, "Hóa đơn #" + id + " đã thanh toán.");
                    else flashError(req, "Chỉ thanh toán được hóa đơn đang \"Chưa thanh toán\".");
                    break;
                case "cancel":
                    if (dao.huy(id)) flash(req, "Đã hủy hóa đơn #" + id + " và hoàn lại tồn kho.");
                    else flashError(req, "Chỉ hủy được hóa đơn đang \"Chưa thanh toán\".");
                    break;
                case "delete":
                    if (dao.delete(id)) flash(req, "Đã xóa hóa đơn #" + id + ".");
                    else flashError(req, "Chỉ xóa được hóa đơn đã hủy.");
                    break;
                case "soban": {
                    String soBan = Validator.trim(req.getParameter("soBan"));
                    if (soBan.length() > 20) {
                        flashError(req, "Số bàn tối đa 20 ký tự.");
                    } else if (dao.capNhatSoBan(id, soBan)) {
                        flash(req, "Đã cập nhật hóa đơn #" + id + ".");
                    } else {
                        flashError(req, "Chỉ sửa được hóa đơn đang \"Chưa thanh toán\".");
                    }
                    redirect(req, resp, "/admin/hoadon?id=" + id);
                    return;
                }
                default:
                    break;
            }
        } catch (SQLException e) {
            flashError(req, "Lỗi CSDL: " + e.getMessage());
        }
        redirect(req, resp, "/admin/hoadon");
    }
}
