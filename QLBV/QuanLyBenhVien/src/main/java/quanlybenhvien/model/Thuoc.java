package quanlybenhvien.model;

import java.io.Serializable;

public class Thuoc implements Serializable {
    private String maThuoc;
    private String tenThuoc;
    private String lieuLuong;
    private int soLanDung;
    private int soNgayDung;
    private double donGia;

    public Thuoc() {}

    // Constructor 5 tham số (dùng cho BacSiFrame)
    public Thuoc(String maThuoc, String tenThuoc, String lieuLuong, int soLanDung, int soNgayDung) {
        this.maThuoc = maThuoc;
        this.tenThuoc = tenThuoc;
        this.lieuLuong = lieuLuong;
        this.soLanDung = soLanDung;
        this.soNgayDung = soNgayDung;
        this.donGia = 0.0;
    }

    // Constructor 6 tham số (dùng cho NhaThuocFrame)
    public Thuoc(String maThuoc, String tenThuoc, String lieuLuong, int soLanDung, int soNgayDung, double donGia) {
        this.maThuoc = maThuoc;
        this.tenThuoc = tenThuoc;
        this.lieuLuong = lieuLuong;
        this.soLanDung = soLanDung;
        this.soNgayDung = soNgayDung;
        this.donGia = donGia;
    }

    // Getters & Setters
    public String getMaThuoc() { return maThuoc; }
    public void setMaThuoc(String maThuoc) { this.maThuoc = maThuoc; }

    public String getTenThuoc() { return tenThuoc; }
    public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }

    public String getLieuLuong() { return lieuLuong; }
    public void setLieuLuong(String lieuLuong) { this.lieuLuong = lieuLuong; }

    public int getSoLanDung() { return soLanDung; }
    public void setSoLanDung(int soLanDung) { this.soLanDung = soLanDung; }

    public int getSoNgayDung() { return soNgayDung; }
    public void setSoNgayDung(int soNgayDung) { this.soNgayDung = soNgayDung; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
}