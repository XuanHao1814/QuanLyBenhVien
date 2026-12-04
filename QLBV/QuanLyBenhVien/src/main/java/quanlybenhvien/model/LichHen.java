package quanlybenhvien.model;

import java.io.Serializable;

public class LichHen implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maLichHen;
    private String ngayHen;
    private BenhNhan benhNhan;
    private BacSi bacSi;
    private String ghiChu;

    public LichHen() {
    }

    public LichHen(String maLichHen, String ngayHen, BenhNhan benhNhan, BacSi bacSi, String ghiChu) {
        this.maLichHen = maLichHen;
        this.ngayHen = ngayHen;
        this.benhNhan = benhNhan;
        this.bacSi = bacSi;
        this.ghiChu = ghiChu;
    }

    // --- CÁC PHƯƠNG THỨC GETTER / SETTER BỔ SUNG ---
    public String getMaLichHen() {
        return maLichHen;
    }

    public void setMaLichHen(String maLichHen) {
        this.maLichHen = maLichHen;
    }

    public String getNgayHen() {
        return ngayHen;
    }

    public void setNgayHen(String ngayHen) {
        this.ngayHen = ngayHen;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public BacSi getBacSi() {
        return bacSi;
    }

    public void setBacSi(BacSi bacSi) {
        this.bacSi = bacSi;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public void hienThi() {
        System.out.println("Lich hen: " + maLichHen + " | Ngay: " + ngayHen + 
                           " | BN: " + (benhNhan != null ? benhNhan.getHoTen() : "N/A") + 
                           " | BS: " + (bacSi != null ? bacSi.getHoTen() : "N/A"));
    }
}