package quanlybenhvien;

import quanlybenhvien.server.DB4OManager;
import quanlybenhvien.model.BenhNhan;
import quanlybenhvien.model.BacSi;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DB4OManager dbManager = new DB4OManager();

        System.out.println("=== TEST CRUD DB4O ===");

        // 1. CREATE: Tạo bệnh nhân & bác sĩ mới
        BenhNhan bn1 = new BenhNhan("BN01", "Trần Quang Dũng", "09/05/2005", "Nam", "0912345678", "Hà Nội");

        dbManager.save(bn1);

        // 2. READ: Lấy danh sách bệnh nhân
        System.out.println("\n--- Danh sách Bệnh nhân trong DB ---");
        List<BenhNhan> dsBenhNhan = dbManager.getAll(BenhNhan.class);
        for (BenhNhan bn : dsBenhNhan) {
            bn.hienThiThongTin();
        }

        // 3. FIND BY KEY: Tìm bệnh nhân BN01
        System.out.println("\n--- Tìm Bệnh nhân BN01 ---");
        BenhNhan timBN = dbManager.findBenhNhanByMa("BN01");
        if (timBN != null) {
            timBN.hienThiThongTin();
        } else {
            System.out.println("Không tìm thấy!");
        }
    }
}