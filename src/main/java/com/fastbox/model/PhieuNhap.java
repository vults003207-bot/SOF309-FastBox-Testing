package com.fastbox.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PhieuNhap {
    private int maPN;
    private int userId;
    private String tenNguoiLap;
    private String nhaCungCap;
    private Timestamp ngayNhap;
    private BigDecimal tongTien;
    private String ghiChu;
    private int soMatHang;
    private List<ChiTietPhieuNhap> chiTiet = new ArrayList<>();

    public int getMaPN() { return maPN; }
    public void setMaPN(int maPN) { this.maPN = maPN; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTenNguoiLap() { return tenNguoiLap; }
    public void setTenNguoiLap(String tenNguoiLap) { this.tenNguoiLap = tenNguoiLap; }
    public String getNhaCungCap() { return nhaCungCap; }
    public void setNhaCungCap(String nhaCungCap) { this.nhaCungCap = nhaCungCap; }
    public Timestamp getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(Timestamp ngayNhap) { this.ngayNhap = ngayNhap; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public int getSoMatHang() { return soMatHang; }
    public void setSoMatHang(int soMatHang) { this.soMatHang = soMatHang; }
    public List<ChiTietPhieuNhap> getChiTiet() { return chiTiet; }
    public void setChiTiet(List<ChiTietPhieuNhap> chiTiet) { this.chiTiet = chiTiet; }
}
