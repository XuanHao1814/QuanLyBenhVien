package quanlybenhvien.model;

public class BacSi extends Nguoi {
    private String chuyenKhoa;
    private String trinhDo;
    private String tenTaiKhoan;
    private String matKhau;

    public BacSi() {
        super();
    }

    public BacSi(String maNguoi, String hoTen, String ngaySinh, String gioiTinh, String soDienThoai, String diaChi, 
                 String chuyenKhoa, String trinhDo, String tenTaiKhoan, String matKhau) {
        super(maNguoi, hoTen, ngaySinh, gioiTinh, soDienThoai, diaChi);
        this.chuyenKhoa = chuyenKhoa;
        this.trinhDo = trinhDo;
        this.tenTaiKhoan = tenTaiKhoan;
        this.matKhau = matKhau;
    }

    // Getters & Setters
    public String getChuyenKhoa() { return chuyenKhoa; }
    public void setChuyenKhoa(String chuyenKhoa) { this.chuyenKhoa = chuyenKhoa; }

    public String getTrinhDo() { return trinhDo; }
    public void setTrinhDo(String trinhDo) { this.trinhDo = trinhDo; }

    public String getTenTaiKhoan() { return tenTaiKhoan; }
    public void setTenTaiKhoan(String tenTaiKhoan) { this.tenTaiKhoan = tenTaiKhoan; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
}