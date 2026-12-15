package com.fastbox.model;

import java.math.BigDecimal;

/** Một dòng trong hóa đơn đang lập (lưu trong session của Nhân viên Order). */
public class CartItem {
    private MonAn monAn;
    private int soLuong;
    private String ghiChu = "";

    public CartItem(MonAn monAn, int soLuong) {
        this.monAn = monAn;
        this.soLuong = soLuong;
    }

    public MonAn getMonAn() { return monAn; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public BigDecimal getThanhTien() {
        return monAn.getDonGia().multiply(BigDecimal.valueOf(soLuong));
    }
}
