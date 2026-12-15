package com.fastbox.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Mở kết nối JDBC tới SQL Server.
 * ==> SỬA USER / PASSWORD cho đúng với SQL Server trên máy bạn.
 */
public class DBContext {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=QuanLyQuanAn;"
            + "encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "030709";   // <-- đổi mật khẩu sa của bạn

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Không tìm thấy driver mssql-jdbc", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
