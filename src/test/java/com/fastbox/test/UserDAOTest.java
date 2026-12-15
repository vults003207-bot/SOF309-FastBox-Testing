
package com.fastbox.test;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import com.fastbox.dao.UserDAO;
import com.fastbox.model.User;

public class UserDAOTest {

    private final UserDAO userDAO = new UserDAO();

    // LOGIN-01: Đăng nhập đúng
    @Test
    public void testLoginThanhCong() throws SQLException {
        User user = userDAO.login("admin", "123456");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
    }

    // LOGIN-02: Sai mật khẩu
    @Test
    public void testLoginSaiMatKhau() throws SQLException {
        User user = userDAO.login("admin", "sai123");

        assertNull(user);
    }

    // LOGIN-03: Tài khoản không tồn tại
    @Test
    public void testTaiKhoanKhongTonTai() throws SQLException {
        User user = userDAO.login("khongtontai", "123456");

        assertNull(user);
    }

    // LOGIN-04: Tài khoản bị khóa
    @Test
    public void testTaiKhoanBiKhoa() throws SQLException {
        User user = userDAO.login("test_locked_user", "123456");

        assertNull(user);
    }
    

    // LOGIN-05: Tên đăng nhập để trống
    @Test
    public void testUsernameRong() throws SQLException {
        User user = userDAO.login("", "123456");
        assertNull(user);
    }

    // LOGIN-06: Mật khẩu để trống
    @Test
    public void testPasswordRong() throws SQLException {
        User user = userDAO.login("admin", "");
        assertNull(user);
    }

    // LOGIN-07: Cả tên đăng nhập và mật khẩu đều sai
    @Test
    public void testSaiCaUsernameVaPassword() throws SQLException {
        User user = userDAO.login("abcxyz", "abcdef");
        assertNull(user);
    }
    



}
