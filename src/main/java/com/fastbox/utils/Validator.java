package com.fastbox.utils;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Các hàm kiểm tra dữ liệu phía server (Y4). */
public class Validator {

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /** Trả về số nguyên, hoặc null nếu không hợp lệ. */
    public static Integer toInt(String s) {
        try {
            return Integer.valueOf(trim(s));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Trả về số tiền (bỏ dấu chấm/phẩy ngăn cách), hoặc null nếu không hợp lệ. */
    public static BigDecimal toMoney(String s) {
        try {
            String v = trim(s).replace(".", "").replace(",", "");
            if (v.isEmpty()) {
                return null;
            }
            return new BigDecimal(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate toDate(String s) {
        try {
            return isBlank(s) ? null : LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isPhone(String s) {
        return s != null && s.trim().matches("0\\d{9,10}");
    }

    public static boolean isUsername(String s) {
        return s != null && s.trim().matches("[A-Za-z0-9_]{3,50}");
    }
}
