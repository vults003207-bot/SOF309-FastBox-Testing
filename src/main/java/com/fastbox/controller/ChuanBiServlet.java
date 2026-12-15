package com.fastbox.controller;

import com.fastbox.dao.HoaDonDAO;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Trang Nhân viên chuẩn bị đơn: Xem hóa đơn + Cập nhật trạng thái chuẩn bị món. */
@WebServlet("/chuanbi")
public class ChuanBiServlet extends BaseServlet {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsHoaDon", hoaDonDAO.findCanChuanBi());
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi CSDL: " + e.getMessage());
        }
        render(req, resp, "chuanbi/chuanbi.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String trangThai = Validator.trim(req.getParameter("trangThai"));
        try {
            if ("caDon".equals(req.getParameter("action"))) {
                int maHD = intParam(req, "maHD", 0);
                hoaDonDAO.capNhatTrangThaiCaDon(maHD, trangThai);
                if (HoaDonDAO.DA_XONG.equals(trangThai)) {
                    flash(req, "Hóa đơn #" + maHD + " đã chuẩn bị xong, giao cho quầy Order.");
                }
            } else {
                int maCTHD = intParam(req, "maCTHD", 0);
                if (!hoaDonDAO.capNhatTrangThaiMon(maCTHD, trangThai)) {
                    flashError(req, "Trạng thái không hợp lệ.");
                }
            }
        } catch (SQLException e) {
            flashError(req, e.getMessage());
        }
        redirect(req, resp, "/chuanbi");
    }
}
