package quanlybenhvien.server;

import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import java.io.File;
import quanlybenhvien.model.*;

public class KhoiTaoDuLieuChuan {
    public static void main(String[] args) {
        String dbFile = "benhvien.db4o"; 

        System.out.println("=== TIẾN HÀNH LÀM SẠCH VÀ NẠP TOÀN BỘ CSDL Y TẾ CHUẨN ===");
        
        // 1. Xóa file database cũ để loại bỏ rác
        File f = new File(dbFile);
        if (f.exists()) {
            f.delete();
            System.out.println("-> Đã dọn dẹp file CSDL cũ!");
        }

        // 2. Nạp dữ liệu toàn diện
        ObjectContainer db = Db4oEmbedded.openFile(Db4oEmbedded.newConfiguration(), dbFile);
        try {
            // ================= 1. NẠP PHÒNG KHÁM =================
            PhongKham pk1 = new PhongKham("PK101", "Phòng Khám Nội Tổng Quát", "Khoa Nội", "Máy đo huyết áp, Ống nghe Littmann");
            PhongKham pk2 = new PhongKham("PK102", "Phòng Khám Ngoại & Chấn Thương", "Khoa Ngoại", "Bộ nẹp xương, Bàn tiểu phẫu");
            PhongKham pk3 = new PhongKham("PK201", "Phòng Khám Tai Mũi Họng", "Khoa Tai Mũi Họng", "Máy nội soi tai mũi họng HD");
            db.store(pk1); db.store(pk2); db.store(pk3);

            // ================= 2. NẠP BÁC SĨ =================
            BacSi bs1 = new BacSi("BS01", "Nguyễn Văn An", "01/01/1980", "Nam", "0912345678", "Hà Nội", "Nội khoa", "Tiến sĩ Y khoa", "bs_an", "123");
            BacSi bs2 = new BacSi("BS02", "Trần Thị Mai", "10/05/1985", "Nữ", "0987654321", "Đà Nẵng", "Tai Mũi Họng", "Thạc sĩ Bác sĩ", "bs_mai", "123");
            BacSi bs3 = new BacSi("BS03", "Trần Văn Cường", "12/08/1982", "Nam", "0934112233", "TP.HCM", "Ngoại khoa", "Bác sĩ Chuyên khoa II", "bs_cuong", "123");
            db.store(bs1); db.store(bs2); db.store(bs3);

            // ================= 3. NẠP BỆNH NHÂN =================
            BenhNhan bn1 = new BenhNhan("BN01", "Lê Hoàng Nam", "12/04/1990", "Nam", "0905112233", "Hà Nội");
            BenhNhan bn2 = new BenhNhan("BN02", "Phạm Thu Hà", "25/08/1995", "Nữ", "0918445566", "Đà Nẵng");
            BenhNhan bn3 = new BenhNhan("BN03", "Trần Quốc Bảo", "05/11/1982", "Nam", "0934778899", "TP. Hồ Chí Minh");
            db.store(bn1); db.store(bn2); db.store(bn3);

            // ================= 4. NẠP LỊCH HẸN =================
            LichHen lh1 = new LichHen("LH01", "15/09/2026 08:30", bn1, bs1, "Khám tổng quát định kỳ");
            LichHen lh2 = new LichHen("LH02", "15/09/2026 09:30", bn2, bs2, "Đau rát họng, ho khan sốt nhẹ");
            LichHen lh3 = new LichHen("LH03", "16/09/2026 14:00", bn3, bs3, "Tái khám sau phẫu thuật dây chằng");
            db.store(lh1); db.store(lh2); db.store(lh3);

            // ================= 5. NẠP THUỐC & ĐƠN THUỐC (CHO NHÀ THUỐC) =================
            Thuoc t1 = new Thuoc("TH01", "Paracetamol 500mg", "1 viên", 2, 5, 5000);
            Thuoc t2 = new Thuoc("TH02", "Amoxicillin 500mg", "1 viên", 2, 7, 10000);
            Thuoc t3 = new Thuoc("TH03", "Panadol Extra", "1 viên", 2, 3, 7000);
            Thuoc t4 = new Thuoc("TH04", "Vitamin C 500mg", "1 viên", 1, 10, 3000);

            // Đơn thuốc 1: ĐANG CHỜ PHÁT THUỐC (để Nhà thuốc có đơn cần duyệt)
            DonThuoc dt1 = new DonThuoc("DT01", "BN01", "Lê Hoàng Nam", "12/09/2026", "Uống sau khi ăn no", 0);
            dt1.themThuoc(t1);
            dt1.themThuoc(t2);
            dt1.setTrangThai("Chờ phát thuốc");
            db.store(dt1);

            // Đơn thuốc 2: ĐÃ PHÁT THUỐC (để có lịch sử)
            DonThuoc dt2 = new DonThuoc("DT02", "BN02", "Phạm Thu Hà", "11/09/2026", "Kiêng nước đá, uống nhiều nước ấm", 0);
            dt2.themThuoc(t3);
            dt2.themThuoc(t4);
            dt2.setTrangThai("Đã phát thuốc");
            db.store(dt2);

            // ================= 6. NẠP HỒ SƠ KHÁM & XÉT NGHIỆM =================
            // Hồ sơ 1: ĐÃ CÓ KẾT QUẢ XÉT NGHIỆM & ẢNH X-QUANG
            HoSoKhamBenh hs1 = new HoSoKhamBenh("HS01", "11/09/2026", "Sốt cao, ho có đờm, tức ngực", "Viêm phế quản cấp", pk1);
            hs1.setBenhNhan(bn1);
            hs1.setDonThuoc(dt1);
            hs1.setKetQuaXetNghiem("Bạch cầu tăng nhẹ (11.5 G/L), PCR âm tính, không có tổn thương mô kẽ");
            HinhAnhYKhoa ha1 = new HinhAnhYKhoa("HA01", "Ảnh chụp X-Quang Phổi", "11/09/2026", "C:/Data/xquang_phoi_bn01.jpg");
            hs1.setHinhAnhYKhoa(ha1);
            db.store(hs1);

            // Hồ sơ 2: CHỜ XÉT NGHIỆM (để bên Phân hệ Xét nghiệm có việc để làm)
            HoSoKhamBenh hs2 = new HoSoKhamBenh("HS02", "12/09/2026", "Đau rát cổ họng, amidan sưng to", "Viêm Amidan mủ", pk3);
            hs2.setBenhNhan(bn2);
            hs2.setDonThuoc(dt2);
            hs2.setKetQuaXetNghiem("Chưa có"); // <-- Bên Xét nghiệm sẽ chọn hồ sơ này để nhập kết quả
            db.store(hs2);

            // ================= 7. NẠP HÓA ĐƠN THANH TOÁN (CHO VIỆN PHÍ) =================
            // Sửa thành 8 tham số khớp chuẩn với Model HoaDon của bạn:
            double tienKham = 100000.0;
            double tienThuoc = dt2.getTongTien();
            double tongCong = tienKham + tienThuoc;

            HoaDon hd1 = new HoaDon(
                "HD01", 
                "DT02", 
                "Phạm Thu Hà", 
                "11/09/2026", 
                tienKham, 
                tienThuoc, 
                tongCong, 
                "Đã thanh toán"
            );
            db.store(hd1);

            db.commit();
            System.out.println("✅ KHỞI TẠO HOÀN TẤT 100% TẤT CẢ CÁC PHÂN HỆ Y TẾ!");
            System.out.println("-> Quản trị: Có BS, BN, Lịch hẹn");
            System.out.println("-> Bác sĩ: Có bệnh nhân, hồ sơ khám, phòng khám");
            System.out.println("-> Xét nghiệm: Có HS02 chờ làm kết quả, HS01 đã có ảnh X-quang");
            System.out.println("-> Nhà thuốc: Có DT01 'Chờ phát thuốc', DT02 'Đã phát thuốc'");

        } catch (Exception e) {
            System.err.println("Lỗi nạp dữ liệu: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
    }
}