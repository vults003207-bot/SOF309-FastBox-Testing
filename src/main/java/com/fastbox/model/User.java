package com.fastbox.model;

public class User {
    private int userId;
    private String fullName;
    private String username;
    private String password;
    private String phoneNumber;
    private String role;      // ADMIN / ORDER / CHUANBI
    private boolean status;   // true: hoạt động

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }

    public String getRoleName() {
        if ("ADMIN".equals(role)) return "Admin";
        if ("ORDER".equals(role)) return "Nhân viên Order";
        if ("CHUANBI".equals(role)) return "Nhân viên chuẩn bị đơn";
        return role;
    }
}
