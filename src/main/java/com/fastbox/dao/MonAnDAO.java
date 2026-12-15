package com.fastbox.dao;

import com.fastbox.model.MonAn;
import com.fastbox.utils.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MonAnDAO {

    private MonAn map(ResultSet rs) throws SQLException {
        MonAn m = new MonAn();
        m.setMaMon(rs.getInt("MaMon"));
        m.setTenMon(rs.getString("TenMon"));
        m.setLoaiMon(rs.getString("LoaiMon"));
        m.setDonGia(rs.getBigDecimal("DonGia"));
        m.setDonViTinh(rs.getString("DonViTinh"));
        m.setSoLuongTon(rs.getInt("SoLuongTon"));
        m.setHinhAnh(rs.getString("HinhAnh"));
        m.setTrangThai(rs.getBoolean("TrangThai"));
        return m;
    }

    /**
     * Tìm món.
     * @param keyword   tên món (có thể rỗng)
     * @param loai      loại món (rỗng = tất cả)
     * @param chiDangBan true: chỉ lấy món đang bán
     */
    public List<MonAn> search(String keyword, String loai, boolean chiDangBan) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM MonAn WHERE TenMon LIKE ?");
        boolean coLoai = loai != null && !loai.isBlank();
        if (coLoai) {
            sql.append(" AND LoaiMon = ?");
        }
        if (chiDangBan) {
            sql.append(" AND TrangThai = 1");
        }
        sql.append(" ORDER BY LoaiMon, TenMon");
        List<MonAn> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + (keyword == null ? "" : keyword.trim()) + "%");
            if (coLoai) {
                ps.setString(2, loai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public List<String> findLoaiMon() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT LoaiMon FROM MonAn WHERE LoaiMon IS NOT NULL ORDER BY LoaiMon";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    /** Món đang bán còn ít hàng (<= nguong). */
    public List<MonAn> findSapHet(int nguong) throws SQLException {
        String sql = "SELECT * FROM MonAn WHERE TrangThai = 1 AND SoLuongTon <= ? ORDER BY SoLuongTon";
        List<MonAn> list = new ArrayList<>();
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nguong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public MonAn findById(int id) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM MonAn WHERE MaMon = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Thêm món mới: tồn kho ban đầu = 0, tăng khi nhập hàng. */
    public void insert(MonAn m) throws SQLException {
        String sql = "INSERT INTO MonAn (TenMon, LoaiMon, DonGia, DonViTinh, SoLuongTon, HinhAnh, TrangThai) VALUES (?, ?, ?, ?, 0, ?, ?)";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setString(2, m.getLoaiMon());
            ps.setBigDecimal(3, m.getDonGia());
            ps.setString(4, m.getDonViTinh());
            ps.setString(5, m.getHinhAnh());
            ps.setBoolean(6, m.isTrangThai());
            ps.executeUpdate();
        }
    }

    public void update(MonAn m) throws SQLException {
        String sql = "UPDATE MonAn SET TenMon = ?, LoaiMon = ?, DonGia = ?, DonViTinh = ?, HinhAnh = ?, TrangThai = ? WHERE MaMon = ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setString(2, m.getLoaiMon());
            ps.setBigDecimal(3, m.getDonGia());
            ps.setString(4, m.getDonViTinh());
            ps.setString(5, m.getHinhAnh());
            ps.setBoolean(6, m.isTrangThai());
            ps.setInt(7, m.getMaMon());
            ps.executeUpdate();
        }
    }

    /**
     * Xóa món. Nếu món đã có trong hóa đơn / phiếu nhập (ràng buộc khóa ngoại)
     * thì chuyển sang "Ngừng bán" để giữ dữ liệu cũ.
     * @return true nếu xóa hẳn, false nếu chỉ ngừng bán
     */
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM MonAn WHERE MaMon = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() != 547) {   // 547 = vi phạm khóa ngoại
                throw e;
            }
            try (Connection c = DBContext.getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE MonAn SET TrangThai = 0 WHERE MaMon = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return false;
        }
    }
}
