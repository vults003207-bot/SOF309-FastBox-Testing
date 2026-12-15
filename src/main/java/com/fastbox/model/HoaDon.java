package com.fastbox.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class HoaDon {
    private int maHD;
    private int userId;
    private String tenNhanVien;
    private String soBan;
    private Timestamp ngayTao;
    private Timestamp ngayThanhToan;
    private BigDecimal tongTien;
    private String trangThaiHD;
    private List<ChiTietHoaDon> chiTiet = new ArrayList<>();

    public int getMaHD() { return maHD; }
    public void setMaHD(int maHD) { this.maHD = maHD; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTenNhanVien() { return tenNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }
    public String getSoBan() { return soBan; }
    public void setSoBan(String soBan) { this.soBan = soBan; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
    public Timestamp getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(Timestamp ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public String getTrangThaiHD() { return trangThaiHD; }
    public void setTrangThaiHD(String trangThaiHD) { this.trangThaiHD = trangThaiHD; }
    public List<ChiTietHoaDon> getChiTiet() { return chiTiet; }
    public void setChiTiet(List<ChiTietHoaDon> chiTiet) { this.chiTiet = chiTiet; }
}
