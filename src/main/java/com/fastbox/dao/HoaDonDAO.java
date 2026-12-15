package com.fastbox.dao;

import com.fastbox.model.CartItem;
import com.fastbox.model.ChiTietHoaDon;
import com.fastbox.model.HoaDon;
import com.fastbox.utils.DBContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HoaDonDAO {

    public static final String CHUA_THANH_TOAN = "Chưa thanh toán";
    public static final String DA_THANH_TOAN = "Đã thanh toán";
    public static final String DA_HUY = "Đã hủy";

    public static final String CHO_CHUAN_BI = "Chờ chuẩn bị";
    public static final String DANG_CHUAN_BI = "Đang chuẩn bị";
    public static final String DA_XONG = "Đã xong";

    private static final String SELECT_HD =
            "SELECT h.*, u.FullName FROM HoaDon h JOIN Users u ON h.UserId = u.UserId ";

    private HoaDon mapHoaDon(ResultSet rs) throws SQLException {
        HoaDon h = new HoaDon();
        h.setMaHD(rs.getInt("MaHD"));
        h.setUserId(rs.getInt("UserId"));
        h.setTenNhanVien(rs.getString("FullName"));
        h.setSoBan(rs.getString("SoBan"));
        h.setNgayTao(rs.getTimestamp("NgayTao"));
        h.setNgayThanhToan(rs.getTimestamp("NgayThanhToan"));
        h.setTongTien(rs.getBigDecimal("TongTien"));
        h.setTrangThaiHD(rs.getString("TrangThaiHD"));
        return h;
    }

    private ChiTietHoaDon mapChiTiet(ResultSet rs) throws SQLException {
        ChiTietHoaDon ct = new ChiTietHoaDon();
        ct.setMaCTHD(rs.getInt("MaCTHD"));
        ct.setMaHD(rs.getInt("MaHD"));
        ct.setMaMon(rs.getInt("MaMon"));
        ct.setTenMon(rs.getString("TenMon"));
        ct.setSoLuong(rs.getInt("SoLuong"));
        ct.setDonGia(rs.getBigDecimal("DonGia"));
        ct.setGhiChu(rs.getString("GhiChu"));
        ct.setTrangThaiMon(rs.getString("TrangThaiMon"));
        return ct;
    }

    /**
     * Đặt món (một giao dịch): trừ tồn kho từng món, tạo HoaDon + ChiTietHoaDon, tính TongTien.
     * Nếu một món không đủ hàng thì hủy toàn bộ và báo lỗi.
     * @return mã hóa đơn mới
     */
    public int datMon(int userId, String soBan, Collection<CartItem> items) throws SQLException {
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maHD;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO HoaDon (UserId, SoBan, TrangThaiHD) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, soBan == null || soBan.isBlank() ? null : soBan);
                    ps.setString(3, CHUA_THANH_TOAN);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        maHD = rs.getInt(1);
                    }
                }

                BigDecimal tong = BigDecimal.ZERO;
                for (CartItem it : items) {
                    int maMon = it.getMonAn().getMaMon();
                    BigDecimal gia;
                    // Trừ tồn kho, chỉ thành công khi còn đủ hàng và món đang bán
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE MonAn SET SoLuongTon = SoLuongTon - ? "
                            + "WHERE MaMon = ? AND SoLuongTon >= ? AND TrangThai = 1")) {
                        ps.setInt(1, it.getSoLuong());
                        ps.setInt(2, maMon);
                        ps.setInt(3, it.getSoLuong());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Món \"" + it.getMonAn().getTenMon()
                                    + "\" đã hết hoặc không đủ số lượng.");
                        }
                    }
                    try (PreparedStatement ps = c.prepareStatement("SELECT DonGia FROM MonAn WHERE MaMon = ?")) {
                        ps.setInt(1, maMon);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            gia = rs.getBigDecimal(1);
                        }
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO ChiTietHoaDon (MaHD, MaMon, SoLuong, DonGia, GhiChu, TrangThaiMon) VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setInt(1, maHD);
                        ps.setInt(2, maMon);
                        ps.setInt(3, it.getSoLuong());
                        ps.setBigDecimal(4, gia);
                        ps.setString(5, it.getGhiChu() == null || it.getGhiChu().isBlank() ? null : it.getGhiChu());
                        ps.setString(6, CHO_CHUAN_BI);
                        ps.executeUpdate();
                    }
                    tong = tong.add(gia.multiply(BigDecimal.valueOf(it.getSoLuong())));
                }

                try (PreparedStatement ps = c.prepareStatement("UPDATE HoaDon SET TongTien = ? WHERE MaHD = ?")) {
                    ps.setBigDecimal(1, tong);
                    ps.setInt(2, maHD);
                    ps.executeUpdate();
                }
                c.commit();
                return maHD;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Danh sách hóa đơn theo khoảng ngày tạo, trạng thái, từ khóa (mã HĐ / tên nhân viên). */
    public List<HoaDon> search(Date tuNgay, Date denNgay, String trangThai, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_HD + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (tuNgay != null) {
            sql.append(" AND h.NgayTao >= ?");
            params.add(tuNgay);
        }
        if (denNgay != null) {
            sql.append(" AND h.NgayTao < DATEADD(DAY, 1, ?)");
            params.add(denNgay);
        }
        if (trangThai != null && !trangThai.isBlank()) {
            sql.append(" AND h.TrangThaiHD = ?");
            params.add(trangThai);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (CAST(h.MaHD AS VARCHAR(20)) LIKE ? OR u.FullName LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        sql.append(" ORDER BY h.NgayTao DESC");
        List<HoaDon> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHoaDon(rs));
                }
            }
        }
        return list;
    }

    /** Hóa đơn hôm nay của một nhân viên Order (kèm chi tiết để xem trạng thái chuẩn bị). */
    public List<HoaDon> findHomNayCuaNhanVien(int userId) throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = SELECT_HD + "WHERE h.UserId = ? AND CAST(h.NgayTao AS DATE) = CAST(GETDATE() AS DATE) ORDER BY h.NgayTao DESC";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHoaDon(rs));
                }
            }
            for (HoaDon h : list) {
                h.setChiTiet(findChiTiet(c, h.getMaHD()));
            }
        }
        return list;
    }

    public HoaDon findById(int maHD) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_HD + "WHERE h.MaHD = ?")) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                HoaDon h = mapHoaDon(rs);
                h.setChiTiet(findChiTiet(c, maHD));
                return h;
            }
        }
    }

    private List<ChiTietHoaDon> findChiTiet(Connection c, int maHD) throws SQLException {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT ct.*, m.TenMon FROM ChiTietHoaDon ct JOIN MonAn m ON ct.MaMon = m.MaMon WHERE ct.MaHD = ? ORDER BY ct.MaCTHD";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapChiTiet(rs));
                }
            }
        }
        return list;
    }

    /** Thanh toán: chỉ áp dụng cho hóa đơn "Chưa thanh toán". */
    public boolean thanhToan(int maHD) throws SQLException {
        String sql = "UPDATE HoaDon SET TrangThaiHD = ?, NgayThanhToan = GETDATE() WHERE MaHD = ? AND TrangThaiHD = ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, DA_THANH_TOAN);
            ps.setInt(2, maHD);
            ps.setString(3, CHUA_THANH_TOAN);
            return ps.executeUpdate() > 0;
        }
    }

    /** Sửa số bàn của hóa đơn chưa thanh toán. */
    public boolean capNhatSoBan(int maHD, String soBan) throws SQLException {
        String sql = "UPDATE HoaDon SET SoBan = ? WHERE MaHD = ? AND TrangThaiHD = ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, soBan == null || soBan.isBlank() ? null : soBan.trim());
            ps.setInt(2, maHD);
            ps.setString(3, CHUA_THANH_TOAN);
            return ps.executeUpdate() > 0;
        }
    }

    /** Hủy hóa đơn chưa thanh toán: hoàn lại tồn kho các món (một giao dịch). */
    public boolean huy(int maHD) throws SQLException {
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE HoaDon SET TrangThaiHD = ? WHERE MaHD = ? AND TrangThaiHD = ?")) {
                    ps.setString(1, DA_HUY);
                    ps.setInt(2, maHD);
                    ps.setString(3, CHUA_THANH_TOAN);
                    n = ps.executeUpdate();
                }
                if (n == 0) {
                    c.rollback();
                    return false;
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE m SET m.SoLuongTon = m.SoLuongTon + ct.SoLuong "
                        + "FROM MonAn m JOIN ChiTietHoaDon ct ON m.MaMon = ct.MaMon WHERE ct.MaHD = ?")) {
                    ps.setInt(1, maHD);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Xóa hẳn hóa đơn: chỉ cho phép với hóa đơn đã hủy (chi tiết xóa theo ON DELETE CASCADE). */
    public boolean delete(int maHD) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM HoaDon WHERE MaHD = ? AND TrangThaiHD = ?")) {
            ps.setInt(1, maHD);
            ps.setString(2, DA_HUY);
            return ps.executeUpdate() > 0;
        }
    }

    /** Hóa đơn còn món chưa "Đã xong" (cho trang Nhân viên chuẩn bị đơn), cũ nhất lên trước. */
    public List<HoaDon> findCanChuanBi() throws SQLException {
        String sql = "SELECT ct.*, m.TenMon, h.SoBan, h.NgayTao, h.UserId, h.TongTien, h.TrangThaiHD, h.NgayThanhToan, u.FullName "
                + "FROM ChiTietHoaDon ct "
                + "JOIN HoaDon h ON ct.MaHD = h.MaHD "
                + "JOIN MonAn m ON ct.MaMon = m.MaMon "
                + "JOIN Users u ON h.UserId = u.UserId "
                + "WHERE h.TrangThaiHD <> ? AND ct.MaHD IN ("
                + "   SELECT MaHD FROM ChiTietHoaDon WHERE TrangThaiMon <> ?) "
                + "ORDER BY h.NgayTao, ct.MaCTHD";
        Map<Integer, HoaDon> map = new LinkedHashMap<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, DA_HUY);
            ps.setString(2, DA_XONG);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maHD = rs.getInt("MaHD");
                    HoaDon h = map.get(maHD);
                    if (h == null) {
                        h = mapHoaDon(rs);
                        map.put(maHD, h);
                    }
                    h.getChiTiet().add(mapChiTiet(rs));
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    /** Cập nhật trạng thái chuẩn bị của một món trong hóa đơn. */
    public boolean capNhatTrangThaiMon(int maCTHD, String trangThai) throws SQLException {
        if (!CHO_CHUAN_BI.equals(trangThai) && !DANG_CHUAN_BI.equals(trangThai) && !DA_XONG.equals(trangThai)) {
            return false;
        }
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE ChiTietHoaDon SET TrangThaiMon = ? WHERE MaCTHD = ?")) {
            ps.setString(1, trangThai);
            ps.setInt(2, maCTHD);
            return ps.executeUpdate() > 0;
        }
    }

    /** Đánh dấu tất cả món của một hóa đơn cùng một trạng thái (VD: hoàn thành cả đơn). */
    public int capNhatTrangThaiCaDon(int maHD, String trangThai) throws SQLException {
        if (!DANG_CHUAN_BI.equals(trangThai) && !DA_XONG.equals(trangThai)) {
            return 0;
        }
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE ChiTietHoaDon SET TrangThaiMon = ? WHERE MaHD = ? AND TrangThaiMon <> ?")) {
            ps.setString(1, trangThai);
            ps.setInt(2, maHD);
            ps.setString(3, DA_XONG);
            return ps.executeUpdate();
        }
    }
}
