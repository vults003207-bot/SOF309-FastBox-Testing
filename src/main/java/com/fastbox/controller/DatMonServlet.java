package com.fastbox.controller;

import com.fastbox.dao.HoaDonDAO;
import com.fastbox.dao.MonAnDAO;
import com.fastbox.model.CartItem;
import com.fastbox.model.MonAn;
import com.fastbox.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Trang Nhân viên Order: Xem menu món ăn + Đặt món ăn (theo hóa đơn). */
@WebServlet("/order")
public class DatMonServlet extends BaseServlet {

    private final MonAnDAO monAnDAO = new MonAnDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> cart(HttpSession s) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) s.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            s.setAttribute("cart", cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String loai = Validator.trim(req.getParameter("loai"));
        String q = Validator.trim(req.getParameter("q"));
        try {
            Map<Integer, CartItem> cart = cart(req.getSession());
            BigDecimal tong = BigDecimal.ZERO;
            int soMon = 0;
            for (CartItem it : cart.values()) {
                tong = tong.add(it.getThanhTien());
                soMon += it.getSoLuong();
            }
            req.setAttribute("menu", monAnDAO.search(q, loai, true));
            req.setAttribute("loaiList", monAnDAO.findLoaiMon());
            req.setAttribute("loai", loai);
            req.setAttribute("q", q);
            req.setAttribute("cartItems", cart.values());
            req.setAttribute("tongTien", tong);
            req.setAttribute("soMon", soMon);
            req.setAttribute("donHomNay", hoaDonDAO.findHomNayCuaNhanVien(currentUser(req).getUserId()));
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi CSDL: " + e.getMessage());
        }
        render(req, resp, "order/datmon.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = Validator.trim(req.getParameter("action"));
        Map<Integer, CartItem> cart = cart(req.getSession());
        int maMon = intParam(req, "maMon", 0);
        try {
            switch (action) {
                case "add": {
                    MonAn m = monAnDAO.findById(maMon);
                    int sl = intParam(req, "soLuong", 1);
                    if (m == null || !m.isTrangThai()) {
                        flashError(req, "Món không tồn tại hoặc đã ngừng bán.");
                        break;
                    }
                    CartItem it = cart.get(maMon);
                    int moi = (it == null ? 0 : it.getSoLuong()) + sl;
                    if (sl <= 0 || moi > m.getSoLuongTon()) {
                        flashError(req, "\"" + m.getTenMon() + "\" chỉ còn " + m.getSoLuongTon() + " " + m.getDonViTinh() + ".");
                        break;
                    }
                    if (it == null) {
                        cart.put(maMon, new CartItem(m, sl));
                    } else {
                        it.setSoLuong(moi);
                    }
                    break;
                }
                case "update": {
                    CartItem it = cart.get(maMon);
                    if (it == null) break;
                    int sl = intParam(req, "soLuong", it.getSoLuong());
                    String ghiChu = Validator.trim(req.getParameter("ghiChu"));
                    if (ghiChu.length() > 200) {
                        flashError(req, "Ghi chú tối đa 200 ký tự.");
                        break;
                    }
                    if (sl <= 0) {
                        cart.remove(maMon);
                        break;
                    }
                    MonAn m = monAnDAO.findById(maMon);
                    if (m != null && sl > m.getSoLuongTon()) {
                        flashError(req, "\"" + m.getTenMon() + "\" chỉ còn " + m.getSoLuongTon() + " " + m.getDonViTinh() + ".");
                        break;
                    }
                    it.setSoLuong(sl);
                    it.setGhiChu(ghiChu);
                    break;
                }
                case "remove":
                    cart.remove(maMon);
                    break;
                case "clear":
                    cart.clear();
                    break;
                case "checkout": {
                    String hinhThuc = Validator.trim(req.getParameter("hinhThuc"));
                    String soBan = Validator.trim(req.getParameter("soBan"));
                    if (cart.isEmpty()) {
                        flashError(req, "Hóa đơn chưa có món nào.");
                        break;
                    }
                    if ("taiCho".equals(hinhThuc) && soBan.isEmpty()) {
                        flashError(req, "Vui lòng nhập số bàn (hoặc chọn Mang đi).");
                        break;
                    }
                    if (soBan.length() > 20) {
                        flashError(req, "Số bàn tối đa 20 ký tự.");
                        break;
                    }
                    int maHD = hoaDonDAO.datMon(currentUser(req).getUserId(),
                            "mangDi".equals(hinhThuc) ? null : soBan, cart.values());
                    cart.clear();
                    flash(req, "Đặt món thành công! Hóa đơn #" + maHD + " đã được gửi sang bộ phận chuẩn bị.");
                    break;
                }
                default:
                    break;
            }
        } catch (SQLException e) {
            flashError(req, e.getMessage());
        }
        String back = "/order";
        String loai = req.getParameter("loai");
        if (loai != null && !loai.isBlank()) {
            back += "?loai=" + java.net.URLEncoder.encode(loai, java.nio.charset.StandardCharsets.UTF_8);
        }
        redirect(req, resp, back);
    }
}
