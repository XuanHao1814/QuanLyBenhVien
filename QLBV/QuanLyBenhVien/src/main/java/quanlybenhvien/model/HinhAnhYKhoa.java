package quanlybenhvien.model;

import java.io.Serializable;

public class HinhAnhYKhoa implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maAnh;
    private String loaiAnh;    // "X-quang", "CT", "MRI", "Siêu âm"
    private String ngayChup;
    private String duongDanFile;

    public HinhAnhYKhoa(String maAnh, String loaiAnh, String ngayChup, String duongDanFile) {
        this.maAnh = maAnh;
        this.loaiAnh = loaiAnh;
        this.ngayChup = ngayChup;
        this.duongDanFile = duongDanFile;
    }

    public String getMaAnh() { return maAnh; }
    public void setMaAnh(String maAnh) { this.maAnh = maAnh; }

    public String getLoaiAnh() { return loaiAnh; }
    public void setLoaiAnh(String loaiAnh) { this.loaiAnh = loaiAnh; }

    public String getNgayChup() { return ngayChup; }
    public void setNgayChup(String ngayChup) { this.ngayChup = ngayChup; }

    public String getDuongDanFile() { return duongDanFile; }
    public void setDuongDanFile(String duongDanFile) { this.duongDanFile = duongDanFile; }
}