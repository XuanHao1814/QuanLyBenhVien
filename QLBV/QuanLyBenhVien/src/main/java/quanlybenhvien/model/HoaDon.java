package quanlybenhvien.model;

import java.io.Serializable;

public class HoaDon implements Serializable {
    private String maHoaDon;
    private String maBN;
    private String tenBN;
    private String maDonThuoc;
    private double tienKham;
    private double tienThuoc;
    private double tongTien;
    private String ngayThanhToan;
    private String trangThai;

    public HoaDon() {}

    public HoaDon(String maHoaDon, String maBN, String tenBN, String maDonThuoc, double tienKham, double tienThuoc, double tongTien, String ngayThanhToan) {
        this.maHoaDon = maHoaDon;
        this.maBN = maBN;
        this.tenBN = tenBN;
        this.maDonThuoc = maDonThuoc;
        this.tienKham = tienKham;
        this.tienThuoc = tienThuoc;
        this.tongTien = tongTien;
        this.ngayThanhToan = ngayThanhToan;
        this.trangThai = "Đã thanh toán";
    }

    // Các Getter và Setter còn thiếu
    public String getMaBN() { return maBN; }
    public void setMaBN(String maBN) { this.maBN = maBN; }

    public String getTenBN() { return tenBN; }
    public void setTenBN(String tenBN) { this.tenBN = tenBN; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getMaDonThuoc() { return maDonThuoc; }
    public void setMaDonThuoc(String maDonThuoc) { this.maDonThuoc = maDonThuoc; }

    public double getTienKham() { return tienKham; }
    public void setTienKham(double tienKham) { this.tienKham = tienKham; }

    public double getTienThuoc() { return tienThuoc; }
    public void setTienThuoc(double tienThuoc) { this.tienThuoc = tienThuoc; }

    public String getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(String ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}