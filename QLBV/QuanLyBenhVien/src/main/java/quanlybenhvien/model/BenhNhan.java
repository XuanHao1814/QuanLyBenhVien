package quanlybenhvien.model;

public class BenhNhan extends Nguoi {

    public BenhNhan() {
        super();
    }

    public BenhNhan(String maNguoi, String hoTen, String ngaySinh, String gioiTinh, String soDienThoai, String diaChi) {
        super(maNguoi, hoTen, ngaySinh, gioiTinh, soDienThoai, diaChi);
    }

    @Override
    public void hienThiThongTin() {
        System.out.print("[BENH NHAN] ");
        super.hienThiThongTin();
    }
}