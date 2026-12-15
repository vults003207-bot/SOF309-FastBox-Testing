
package com.fastbox.test;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.fastbox.utils.PasswordUtil;

public class LoginTest {

    // Kiểm tra mật khẩu đúng
    @Test
    public void testLoginDungMatKhau() {
        boolean result = PasswordUtil.matches("123456", "123456");
        assertTrue(result);
    }

    // Kiểm tra mật khẩu sai
    @Test
    public void testLoginSaiMatKhau() {
        boolean result = PasswordUtil.matches("123456", "abcdef");
        assertFalse(result);
    }

    // Kiểm tra mật khẩu rỗng
    @Test
    public void testLoginMatKhauRong() {
        boolean result = PasswordUtil.matches("", "123456");
        assertFalse(result);
    }
}
