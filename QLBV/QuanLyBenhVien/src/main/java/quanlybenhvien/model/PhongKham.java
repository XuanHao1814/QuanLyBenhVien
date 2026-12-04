package quanlybenhvien.model;

import java.io.Serializable;

public class PhongKham implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maPhong;
    private String tenPhong;
    private String khoa;
    private String trangThietBi;

    public PhongKham() {}

    public PhongKham(String maPhong, String tenPhong, String khoa, String trangThietBi) {
        this.maPhong = maPhong;
        this.tenPhong = tenPhong;
        this.khoa = khoa;
        this.trangThietBi = trangThietBi;
    }

    // --- GETTERS & SETTERS ---
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getKhoa() { return khoa; }
    public void setKhoa(String khoa) { this.khoa = khoa; }

    public String getTrangThietBi() { return trangThietBi; }
    public void setTrangThietBi(String trangThietBi) { this.trangThietBi = trangThietBi; }
}