package com.fastbox.utils;

/**
 * Xử lý mật khẩu: lưu và so sánh mật khẩu dạng thường (không băm).
 * Giữ nguyên tên hàm hash/matches để UserDAO không phải sửa.
 */
public class PasswordUtil {

    /** Trả về mật khẩu để lưu vào CSDL (dạng thường, không băm). */
    public static String hash(String password) {
        return password;
    }

    /** So sánh mật khẩu người dùng nhập với mật khẩu lưu trong CSDL. */
    public static boolean matches(String raw, String stored) {
        return raw != null && stored != null && raw.equals(stored);
    }
}
