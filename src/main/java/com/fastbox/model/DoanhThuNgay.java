package com.fastbox.model;

import java.math.BigDecimal;

/** Một dòng thống kê: nhãn (ngày/tháng/năm hoặc tên món) + giá trị. */
public class DoanhThuNgay {
    private String nhan;
    private BigDecimal giaTri;
    private int soLuong;
    private int phanTram;   // độ dài cột biểu đồ (0-100)

    public DoanhThuNgay(String nhan, BigDecimal giaTri, int soLuong) {
        this.nhan = nhan;
        this.giaTri = giaTri;
        this.soLuong = soLuong;
    }

    public String getNhan() { return nhan; }
    public BigDecimal getGiaTri() { return giaTri; }
    public int getSoLuong() { return soLuong; }
    public int getPhanTram() { return phanTram; }
    public void setPhanTram(int phanTram) { this.phanTram = phanTram; }
}
