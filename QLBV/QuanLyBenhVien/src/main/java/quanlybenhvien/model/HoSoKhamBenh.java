package quanlybenhvien.model;

import java.io.Serializable;

public class HoSoKhamBenh implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maHS;
    private String ngayKham;
    private String trieuChung;
    private String chanDoan;
    private PhongKham phongKham;
    private DonThuoc donThuoc;
    private BenhNhan benhNhan;
    private String ketQuaXetNghiem;
    private HinhAnhYKhoa hinhAnhYKhoa; // <-- Đề bài yêu cầu đính kèm hình ảnh

    public HoSoKhamBenh() {}

    public HoSoKhamBenh(String maHS, String ngayKham, String trieuChung, String chanDoan, PhongKham phongKham) {
        this.maHS = maHS;
        this.ngayKham = ngayKham;
        this.trieuChung = trieuChung;
        this.chanDoan = chanDoan;
        this.phongKham = phongKham;
        this.ketQuaXetNghiem = "Chưa có";
    }

    public BenhNhan getBenhNhan() { return benhNhan; }
    public void setBenhNhan(BenhNhan benhNhan) { this.benhNhan = benhNhan; }

    public String getMaHS() { return maHS; }
    public void setMaHS(String maHS) { this.maHS = maHS; }

    public String getNgayKham() { return ngayKham; }
    public void setNgayKham(String ngayKham) { this.ngayKham = ngayKham; }

    public String getTrieuChung() { return trieuChung; }
    public void setTrieuChung(String trieuChung) { this.trieuChung = trieuChung; }

    public String getChanDoan() { return chanDoan; }
    public void setChanDoan(String chanDoan) { this.chanDoan = chanDoan; }

    public PhongKham getPhongKham() { return phongKham; }
    public void setPhongKham(PhongKham phongKham) { this.phongKham = phongKham; }

    public DonThuoc getDonThuoc() { return donThuoc; }
    public void setDonThuoc(DonThuoc donThuoc) { this.donThuoc = donThuoc; }
    
    public String getKetQuaXetNghiem() { return ketQuaXetNghiem; }
    public void setKetQuaXetNghiem(String ketQuaXetNghiem) { this.ketQuaXetNghiem = ketQuaXetNghiem; }

    public HinhAnhYKhoa getHinhAnhYKhoa() { return hinhAnhYKhoa; }
    public void setHinhAnhYKhoa(HinhAnhYKhoa hinhAnhYKhoa) { this.hinhAnhYKhoa = hinhAnhYKhoa; }

    public void hienThi() {
        System.out.println("\n=== HO SO KHAM BENH ===");
        System.out.println("Ma HS: " + maHS + " | Ngay kham: " + ngayKham);
        System.out.println("Trieu chung: " + trieuChung + " | Chan doan: " + chanDoan);
        if (phongKham != null) {
            System.out.println("Phong kham: " + phongKham.getTenPhong());
        }
        if (donThuoc != null) {
            donThuoc.hienThi();
        }
    }

    public String getMaBN() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public String getTenBN() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}