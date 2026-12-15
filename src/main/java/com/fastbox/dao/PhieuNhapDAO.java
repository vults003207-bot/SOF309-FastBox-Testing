package com.fastbox.dao;

import com.fastbox.model.ChiTietPhieuNhap;
import com.fastbox.model.PhieuNhap;
import com.fastbox.utils.DBContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PhieuNhapDAO {

    private PhieuNhap map(ResultSet rs) throws SQLException {
        PhieuNhap p = new PhieuNhap();
        p.setMaPN(rs.getInt("MaPN"));
        p.setUserId(rs.getInt("UserId"));
        p.setTenNguoiLap(rs.getString("FullName"));
        p.setNhaCungCap(rs.getString("NhaCungCap"));
        p.setNgayNhap(rs.getTimestamp("NgayNhap"));
        p.setTongTien(rs.getBigDecimal("TongTien"));
        p.setGhiChu(rs.getString("GhiChu"));
        return p;
    }

    public List<PhieuNhap> findAll() throws SQLException {
        String sql = "SELECT p.*, u.FullName, "
                + "(SELECT COUNT(*) FROM ChiTietPhieuNhap ct WHERE ct.MaPN = p.MaPN) AS SoMatHang "
                + "FROM PhieuNhap p JOIN Users u ON p.UserId = u.UserId ORDER BY p.NgayNhap DESC, p.MaPN DESC";
        List<PhieuNhap> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PhieuNhap p = map(rs);
                p.setSoMatHang(rs.getInt("SoMatHang"));
                list.add(p);
            }
        }
        return list;
    }

    public PhieuNhap findById(int maPN) throws SQLException {
        try (Connection c = DBContext.getConnection()) {
            PhieuNhap p;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT p.*, u.FullName FROM PhieuNhap p JOIN Users u ON p.UserId = u.UserId WHERE p.MaPN = ?")) {
                ps.setInt(1, maPN);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    p = map(rs);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT ct.*, m.TenMon FROM ChiTietPhieuNhap ct JOIN MonAn m ON ct.MaMon = m.MaMon WHERE ct.MaPN = ? ORDER BY ct.MaCTPN")) {
                ps.setInt(1, maPN);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
                        ct.setMaCTPN(rs.getInt("MaCTPN"));
                        ct.setMaPN(rs.getInt("MaPN"));
                        ct.setMaMon(rs.getInt("MaMon"));
                        ct.setTenMon(rs.getString("TenMon"));
                        ct.setSoLuong(rs.getInt("SoLuong"));
                        ct.setGiaNhap(rs.getBigDecimal("GiaNhap"));
                        ct.setHanSuDung(rs.getDate("HanSuDung"));
                        p.getChiTiet().add(ct);
                    }
                }
            }
            p.setSoMatHang(p.getChiTiet().size());
            return p;
        }
    }

    /**
     * Tạo phiếu nhập (một giao dịch): thêm PhieuNhap + ChiTietPhieuNhap,
     * cộng SoLuongTon cho từng món, tính TongTien.
     */
    public int create(int userId, String nhaCungCap, Date ngayNhap, String ghiChu,
                      List<ChiTietPhieuNhap> items) throws SQLException {
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maPN;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO PhieuNhap (UserId, NhaCungCap, NgayNhap, GhiChu) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, nhaCungCap);
                    ps.setDate(3, ngayNhap);
                    ps.setString(4, ghiChu == null || ghiChu.isBlank() ? null : ghiChu);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        maPN = rs.getInt(1);
                    }
                }
                BigDecimal tong = BigDecimal.ZERO;
                for (ChiTietPhieuNhap ct : items) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO ChiTietPhieuNhap (MaPN, MaMon, SoLuong, GiaNhap, HanSuDung) VALUES (?, ?, ?, ?, ?)")) {
                        ps.setInt(1, maPN);
                        ps.setInt(2, ct.getMaMon());
                        ps.setInt(3, ct.getSoLuong());
                        ps.setBigDecimal(4, ct.getGiaNhap());
                        ps.setDate(5, ct.getHanSuDung());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE MonAn SET SoLuongTon = SoLuongTon + ? WHERE MaMon = ?")) {
                        ps.setInt(1, ct.getSoLuong());
                        ps.setInt(2, ct.getMaMon());
                        ps.executeUpdate();
                    }
                    tong = tong.add(ct.getThanhTien());
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE PhieuNhap SET TongTien = ? WHERE MaPN = ?")) {
                    ps.setBigDecimal(1, tong);
                    ps.setInt(2, maPN);
                    ps.executeUpdate();
                }
                c.commit();
                return maPN;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Sửa thông tin chung của phiếu nhập (nhà cung cấp, ngày nhập, ghi chú). */
    public void updateThongTin(int maPN, String nhaCungCap, Date ngayNhap, String ghiChu) throws SQLException {
        String sql = "UPDATE PhieuNhap SET NhaCungCap = ?, NgayNhap = ?, GhiChu = ? WHERE MaPN = ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nhaCungCap);
            ps.setDate(2, ngayNhap);
            ps.setString(3, ghiChu == null || ghiChu.isBlank() ? null : ghiChu);
            ps.setInt(4, maPN);
            ps.executeUpdate();
        }
    }

    /**
     * Xóa phiếu nhập (một giao dịch): trừ lại tồn kho đã cộng.
     * Không cho xóa nếu hàng của phiếu đã bán bớt (tồn kho không đủ để trừ).
     */
    public void delete(int maPN) throws SQLException {
        try (Connection c = DBContext.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<int[]> rows = new ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT MaMon, SoLuong FROM ChiTietPhieuNhap WHERE MaPN = ?")) {
                    ps.setInt(1, maPN);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rows.add(new int[]{rs.getInt(1), rs.getInt(2)});
                        }
                    }
                }
                for (int[] r : rows) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE MonAn SET SoLuongTon = SoLuongTon - ? WHERE MaMon = ? AND SoLuongTon >= ?")) {
                        ps.setInt(1, r[1]);
                        ps.setInt(2, r[0]);
                        ps.setInt(3, r[1]);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Không thể xóa: hàng của phiếu nhập này đã được bán, tồn kho không đủ để trừ lại.");
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM PhieuNhap WHERE MaPN = ?")) {
                    ps.setInt(1, maPN);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
