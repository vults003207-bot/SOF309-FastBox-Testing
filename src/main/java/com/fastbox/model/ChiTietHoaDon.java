package com.fastbox.model;

import java.math.BigDecimal;

public class ChiTietHoaDon {
    private int maCTHD;
    private int maHD;
    private int maMon;
    private String tenMon;
    private int soLuong;
    private BigDecimal donGia;
    private String ghiChu;
    private String trangThaiMon;

    public int getMaCTHD() { return maCTHD; }
    public void setMaCTHD(int maCTHD) { this.maCTHD = maCTHD; }
    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }
    public int getMaMon() { return maMon; }
    public void setMaMon(int maMon) { this.maMon = maMon; }
    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public String getTrangThaiMon() { return trangThaiMon; }
    public void setTrangThaiMon(String trangThaiMon) { this.trangThaiMon = trangThaiMon; }

    public BigDecimal getThanhTien() {
        return donGia == null ? BigDecimal.ZERO : donGia.multiply(BigDecimal.valueOf(soLuong));
    }
}
