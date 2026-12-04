package quanlybenhvien.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DonThuoc implements Serializable {
    private String maDonThuoc;
    private String maBN;
    private String tenBN;
    private String chuanDoan;
    private String trangThai;
    private String ngayKe;
    private String ghiChu;
    private double tongTien;
    private List<Thuoc> danhSachThuoc = new ArrayList<>(); // Bổ sung thuộc tính lưu danh sách thuốc

    public DonThuoc() {}

    public DonThuoc(String maDonThuoc, String ngayTao, String ghiChu) {
        this.maDonThuoc = maDonThuoc;
        this.chuanDoan = ghiChu;
        this.trangThai = "Chờ xuất";
        this.tongTien = 0.0;
        this.danhSachThuoc = new ArrayList<>();
    }

    public DonThuoc(String maDonThuoc, String maBN, String tenBN, String chuanDoan, String trangThai, double tongTien) {
        this.maDonThuoc = maDonThuoc;
        this.maBN = maBN;
        this.tenBN = tenBN;
        this.chuanDoan = chuanDoan;
        this.trangThai = trangThai;
        this.tongTien = tongTien;
        this.danhSachThuoc = new ArrayList<>();
    }

    // Bổ sung phương thức themThuoc để giải quyết lỗi ở BacSiFrame
    public void themThuoc(Thuoc t) {
        if (this.danhSachThuoc == null) {
            this.danhSachThuoc = new ArrayList<>();
        }
        this.danhSachThuoc.add(t);
    }

    // Getter và Setter cho danh sách thuốc
    public List<Thuoc> getDanhSachThuoc() {
        return danhSachThuoc;
    }
    
    public String getNgayKe() {
    return ngayKe != null ? ngayKe : "";
    }

    public void setNgayKe(String ngayKe) {
        this.ngayKe = ngayKe;
    }

    public String getGhiChu() {
        return ghiChu != null ? ghiChu : chuanDoan;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public void setDanhSachThuoc(List<Thuoc> danhSachThuoc) {
        this.danhSachThuoc = danhSachThuoc;
    }
    
    public List<Thuoc> getDsThuoc() {
    return getDanhSachThuoc();
    }

    public void hienThi() {
        System.out.println("--- DON THUOC ---");
        System.out.println("Ma Don Thuoc: " + maDonThuoc);
        System.out.println("Ma BN: " + maBN + " | Ten BN: " + tenBN);
        System.out.println("Chan Doan: " + chuanDoan);
        System.out.println("Trang Thai: " + trangThai + " | Tong Tien: " + tongTien);
    }

    public String getMaDonThuoc() { return maDonThuoc; }
    public void setMaDonThuoc(String maDonThuoc) { this.maDonThuoc = maDonThuoc; }

    public String getMaBN() { return maBN; }
    public void setMaBN(String maBN) { this.maBN = maBN; }

    public String getTenBN() { return tenBN; }
    public void setTenBN(String tenBN) { this.tenBN = tenBN; }

    public String getChuanDoan() { return chuanDoan; }
    public void setChuanDoan(String chuanDoan) { this.chuanDoan = chuanDoan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
}