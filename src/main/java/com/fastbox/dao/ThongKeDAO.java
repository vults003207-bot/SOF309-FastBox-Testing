package com.fastbox.dao;

import com.fastbox.model.DoanhThuNgay;
import com.fastbox.utils.DBContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Thống kê doanh thu (chỉ tính hóa đơn "Đã thanh toán", theo NgayThanhToan). */
public class ThongKeDAO {

    private static final String DK_HOA_DON =
            " TrangThaiHD = N'Đã thanh toán' AND NgayThanhToan >= ? AND NgayThanhToan < DATEADD(DAY, 1, ?) ";

    private BigDecimal zero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    /** [0] = tổng doanh thu, [1] = số hóa đơn. */
    public Object[] tongDoanhThu(Date tu, Date den) throws SQLException {
        String sql = "SELECT SUM(TongTien), COUNT(*) FROM HoaDon WHERE" + DK_HOA_DON;
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, tu);
            ps.setDate(2, den);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Object[]{zero(rs.getBigDecimal(1)), rs.getInt(2)};
            }
        }
    }

    public BigDecimal tongChiPhiNhap(Date tu, Date den) throws SQLException {
        String sql = "SELECT SUM(TongTien) FROM PhieuNhap WHERE NgayNhap >= ? AND NgayNhap < DATEADD(DAY, 1, ?)";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, tu);
            ps.setDate(2, den);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return zero(rs.getBigDecimal(1));
            }
        }
    }

    /**
     * Doanh thu theo kỳ.
     * @param kieu "ngay" | "thang" | "nam"
     */
    public List<DoanhThuNgay> doanhThuTheoKy(Date tu, Date den, String kieu) throws SQLException {
        String nhom;
        if ("nam".equals(kieu)) {
            nhom = "CAST(YEAR(NgayThanhToan) AS VARCHAR(4))";
        } else if ("thang".equals(kieu)) {
            nhom = "RIGHT('0' + CAST(MONTH(NgayThanhToan) AS VARCHAR(2)), 2) + '/' + CAST(YEAR(NgayThanhToan) AS VARCHAR(4))";
        } else {
            nhom = "CONVERT(VARCHAR(10), NgayThanhToan, 103)";
        }
        String sql = "SELECT " + nhom + " AS Nhan, SUM(TongTien) AS DoanhThu, COUNT(*) AS SoHD, MIN(NgayThanhToan) AS SapXep "
                + "FROM HoaDon WHERE" + DK_HOA_DON + "GROUP BY " + nhom + " ORDER BY SapXep";
        List<DoanhThuNgay> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, tu);
            ps.setDate(2, den);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DoanhThuNgay(rs.getString("Nhan"), zero(rs.getBigDecimal("DoanhThu")), rs.getInt("SoHD")));
                }
            }
        }
        tinhPhanTram(list, false);
        return list;
    }

    /** Top món bán chạy (theo số lượng) trong khoảng thời gian. */
    public List<DoanhThuNgay> topMonBanChay(Date tu, Date den, int top) throws SQLException {
        String sql = "SELECT TOP (?) m.TenMon, SUM(ct.SoLuong) AS SL, SUM(ct.SoLuong * ct.DonGia) AS TienBan "
                + "FROM ChiTietHoaDon ct JOIN HoaDon h ON ct.MaHD = h.MaHD JOIN MonAn m ON ct.MaMon = m.MaMon "
                + "WHERE h.TrangThaiHD = N'Đã thanh toán' AND h.NgayThanhToan >= ? AND h.NgayThanhToan < DATEADD(DAY, 1, ?) "
                + "GROUP BY m.TenMon ORDER BY SL DESC";
        List<DoanhThuNgay> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, top);
            ps.setDate(2, tu);
            ps.setDate(3, den);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DoanhThuNgay(rs.getString("TenMon"), zero(rs.getBigDecimal("TienBan")), rs.getInt("SL")));
                }
            }
        }
        tinhPhanTram(list, true);
        return list;
    }

    /** Tính độ dài cột (%) so với giá trị lớn nhất để vẽ biểu đồ bằng CSS. */
    private void tinhPhanTram(List<DoanhThuNgay> list, boolean theoSoLuong) {
        double max = 0;
        for (DoanhThuNgay d : list) {
            max = Math.max(max, theoSoLuong ? d.getSoLuong() : d.getGiaTri().doubleValue());
        }
        for (DoanhThuNgay d : list) {
            double v = theoSoLuong ? d.getSoLuong() : d.getGiaTri().doubleValue();
            d.setPhanTram(max == 0 ? 0 : (int) Math.round(v * 100 / max));
        }
    }
}
