package com.fastbox.controller.admin;

import com.fastbox.controller.BaseServlet;
import com.fastbox.dao.ThongKeDAO;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/** Admin – Quản lý doanh thu. */
@WebServlet("/admin/doanhthu")
public class DoanhThuServlet extends BaseServlet {

    private final ThongKeDAO dao = new ThongKeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate homNay = LocalDate.now();
        LocalDate tu = Validator.toDate(req.getParameter("tuNgay"));
        LocalDate den = Validator.toDate(req.getParameter("denNgay"));
        String kieu = Validator.trim(req.getParameter("kieu"));
        if (!"thang".equals(kieu) && !"nam".equals(kieu)) {
            kieu = "ngay";
        }
        if (tu == null) tu = homNay.withDayOfMonth(1);
        if (den == null) den = homNay;
        if (tu.isAfter(den)) {
            req.setAttribute("error", "\"Từ ngày\" phải trước hoặc bằng \"Đến ngày\". Đã đổi về tháng hiện tại.");
            tu = homNay.withDayOfMonth(1);
            den = homNay;
        }
        try {
            Date t = Date.valueOf(tu);
            Date d = Date.valueOf(den);
            Object[] dt = dao.tongDoanhThu(t, d);
            BigDecimal doanhThu = (BigDecimal) dt[0];
            int soHD = (Integer) dt[1];
            BigDecimal chiPhi = dao.tongChiPhiNhap(t, d);
            req.setAttribute("doanhThu", doanhThu);
            req.setAttribute("soHD", soHD);
            req.setAttribute("chiPhi", chiPhi);
            req.setAttribute("loiNhuan", doanhThu.subtract(chiPhi));
            req.setAttribute("trungBinh", soHD == 0 ? BigDecimal.ZERO
                    : doanhThu.divide(BigDecimal.valueOf(soHD), 0, RoundingMode.HALF_UP));
            req.setAttribute("theoKy", dao.doanhThuTheoKy(t, d, kieu));
            req.setAttribute("topMon", dao.topMonBanChay(t, d, 5));
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi CSDL: " + e.getMessage());
        }
        req.setAttribute("tuNgay", tu.toString());
        req.setAttribute("denNgay", den.toString());
        req.setAttribute("kieu", kieu);
        req.setAttribute("active", "doanhthu");
        render(req, resp, "admin/doanhthu.jsp");
    }
}
