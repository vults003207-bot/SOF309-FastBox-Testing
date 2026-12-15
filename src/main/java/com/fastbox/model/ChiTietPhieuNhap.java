package com.fastbox.model;

import java.math.BigDecimal;
import java.sql.Date;

public class ChiTietPhieuNhap {
    private int maCTPN;
    private int maPN;
    private int maMon;
    private String tenMon;
    private int soLuong;
    private BigDecimal giaNhap;
    private Date hanSuDung;

    public int getMaCTPN() { return maCTPN; }
    public void setMaCTPN(int maCTPN) { this.maCTPN = maCTPN; }
    public int getMaPN() { return maPN; }
    public void setMaPN(int maPN) { this.maPN = maPN; }
    public int getMaMon() { return maMon; }
    public void setMaMon(int maMon) { this.maMon = maMon; }
    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public BigDecimal getGiaNhap() { return giaNhap; }
    public void setGiaNhap(BigDecimal giaNhap) { this.giaNhap = giaNhap; }
    public Date getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(Date hanSuDung) { this.hanSuDung = hanSuDung; }

    public BigDecimal getThanhTien() {
        return giaNhap == null ? BigDecimal.ZERO : giaNhap.multiply(BigDecimal.valueOf(soLuong));
    }
}
