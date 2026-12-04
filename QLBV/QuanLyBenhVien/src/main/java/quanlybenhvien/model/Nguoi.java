package quanlybenhvien.model;

import java.io.Serializable;

public class Nguoi implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String maNguoi;
    private String hoTen;
    private String ngaySinh;
    private String gioiTinh;
    private String soDienThoai;
    private String diaChi;

    public Nguoi() {
    }

    public Nguoi(String maNguoi, String hoTen, String ngaySinh, String gioiTinh, String soDienThoai, String diaChi) {
        this.maNguoi = maNguoi;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
    }

    // Getters
    public String getMaNguoi() { return maNguoi; }
    public String getHoTen() { return hoTen; }
    public String getNgaySinh() { return ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getDiaChi() { return diaChi; }

    // Setters
    public void setMaNguoi(String maNguoi) { this.maNguoi = maNguoi; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public void hienThiThongTin() {
        System.out.println("Ma: " + maNguoi + " | Ho ten: " + hoTen + 
                           " | Ngay sinh: " + ngaySinh + " | Gioi tinh: " + gioiTinh + 
                           " | SDT: " + soDienThoai + " | Dia chi: " + diaChi);
    }
}