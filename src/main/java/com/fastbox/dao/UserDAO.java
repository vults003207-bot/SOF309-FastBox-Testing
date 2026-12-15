package com.fastbox.dao;

import com.fastbox.model.User;
import com.fastbox.utils.DBContext;
import com.fastbox.utils.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("UserId"));
        u.setFullName(rs.getString("FullName"));
        u.setUsername(rs.getString("Username"));
        u.setPassword(rs.getString("Password"));
        u.setPhoneNumber(rs.getString("PhoneNumber"));
        u.setRole(rs.getString("Role"));
        u.setStatus(rs.getBoolean("Status"));
        return u;
    }

    /** Đăng nhập: trả về User nếu đúng tài khoản, mật khẩu và đang hoạt động. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM Users WHERE Username = ? AND Status = 1";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = map(rs);
                    if (PasswordUtil.matches(password, u.getPassword())) {
                        return u;
                    }
                }
            }
        }
        return null;
    }

    public List<User> findAll(String keyword) throws SQLException {
        String sql = "SELECT * FROM Users WHERE FullName LIKE ? OR Username LIKE ? ORDER BY UserId";
        List<User> list = new ArrayList<>();
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public User findById(int id) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Users WHERE UserId = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Kiểm tra trùng username (bỏ qua chính tài khoản đang sửa). */
    public boolean existsUsername(String username, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE Username = ? AND UserId <> ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insert(User u, String rawPassword) throws SQLException {
        String sql = "INSERT INTO Users (FullName, Username, Password, PhoneNumber, Role, Status) VALUES (?, ?, ?, ?, ?, 1)";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getUsername());
            ps.setString(3, PasswordUtil.hash(rawPassword));
            ps.setString(4, u.getPhoneNumber());
            ps.setString(5, u.getRole());
            ps.executeUpdate();
        }
    }

    /** Cập nhật thông tin; nếu rawPassword rỗng thì giữ mật khẩu cũ. */
    public void update(User u, String rawPassword) throws SQLException {
        boolean doiMatKhau = rawPassword != null && !rawPassword.isBlank();
        String sql = "UPDATE Users SET FullName = ?, Username = ?, PhoneNumber = ?, Role = ?"
                + (doiMatKhau ? ", Password = ?" : "") + " WHERE UserId = ?";
        try (Connection c = DBContext.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getFullName());
            ps.setString(i++, u.getUsername());
            ps.setString(i++, u.getPhoneNumber());
            ps.setString(i++, u.getRole());
            if (doiMatKhau) {
                ps.setString(i++, PasswordUtil.hash(rawPassword));
            }
            ps.setInt(i, u.getUserId());
            ps.executeUpdate();
        }
    }

    /** Khóa / mở khóa tài khoản (xóa mềm). */
    public void setStatus(int id, boolean status) throws SQLException {
        try (Connection c = DBContext.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE Users SET Status = ? WHERE UserId = ?")) {
            ps.setBoolean(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
