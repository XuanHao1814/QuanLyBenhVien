package quanlybenhvien.server;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import quanlybenhvien.model.*;

public class DatabaseManager {
    // Chuỗi kết nối Cloud MongoDB Atlas thực tế của bạn
    private static final String CLOUD_URI = "mongodb+srv://haosu18012004_db_user:Admin123456@cluster0.b7ok1rc.mongodb.net/benhvien_anhsang?retryWrites=true&w=majority";
    private static final String DB_NAME = "benhvien_anhsang";

    private MongoDatabase db;

    public DatabaseManager() {
        try {
            MongoClientURI uri = new MongoClientURI(CLOUD_URI);
            MongoClient mongoClient = new MongoClient(uri);
            this.db = mongoClient.getDatabase(DB_NAME);
            System.out.println("✅ DatabaseManager: Đã kết nối sẵn sàng tới MongoDB Atlas Cloud!");
        } catch (Exception e) {
            System.err.println("⚠️ Lỗi kết nối MongoDB Atlas: " + e.getMessage());
        }
    }

    // --- 1. ĐỒNG BỘ BỆNH NHÂN LÊN CLOUD ---
    public void syncBenhNhan(BenhNhan bn) {
        if (db == null || bn == null) return;
        new Thread(() -> {
            try {
                MongoCollection<Document> col = db.getCollection("BenhNhan");
                Document doc = new Document("maBN", bn.getMaNguoi())
                        .append("hoTen", bn.getHoTen())
                        .append("ngaySinh", bn.getNgaySinh())
                        .append("gioiTinh", bn.getGioiTinh())
                        .append("sdt", bn.getSoDienThoai())
                        .append("diaChi", bn.getDiaChi());
                
                col.replaceOne(Filters.eq("maBN", bn.getMaNguoi()), doc, new ReplaceOptions().upsert(true));
                System.out.println("-> [Cloud Mongo] Đã đồng bộ Bệnh nhân: " + bn.getHoTen());
            } catch (Exception e) {
                System.err.println("Lỗi đồng bộ BN lên Mongo: " + e.getMessage());
            }
        }).start();
    }

    // --- 2. ĐỒNG BỘ BÁC SĨ LÊN CLOUD ---
    public void syncBacSi(BacSi bs) {
        if (db == null || bs == null) return;
        new Thread(() -> {
            try {
                MongoCollection<Document> col = db.getCollection("BacSi");
                Document doc = new Document("maBS", bs.getMaNguoi())
                        .append("hoTen", bs.getHoTen())
                        .append("chuyenKhoa", bs.getChuyenKhoa())
                        .append("trinhDo", bs.getTrinhDo())
                        .append("sdt", bs.getSoDienThoai())
                        .append("tenTaiKhoan", bs.getTenTaiKhoan());
                
                col.replaceOne(Filters.eq("maBS", bs.getMaNguoi()), doc, new ReplaceOptions().upsert(true));
                System.out.println("-> [Cloud Mongo] Đã đồng bộ Bác sĩ: " + bs.getHoTen());
            } catch (Exception e) {
                System.err.println("Lỗi đồng bộ BS lên Mongo: " + e.getMessage());
            }
        }).start();
    }

    // --- 3. ĐỒNG BỘ HỒ SƠ KHÁM, ĐƠN THUỐC & ẢNH Y KHOA LÊN CLOUD ---
    public void syncHoSoKham(HoSoKhamBenh hs) {
        if (db == null || hs == null) return;
        new Thread(() -> {
            try {
                MongoCollection<Document> col = db.getCollection("HoSoKhamBenh");

                // Đóng gói mảng danh sách thuốc (nếu có)
                Document docDonThuoc = null;
                if (hs.getDonThuoc() != null) {
                    List<Document> listThuocDoc = new ArrayList<>();
                    if (hs.getDonThuoc().getDsThuoc() != null) {
                        for (Thuoc t : hs.getDonThuoc().getDsThuoc()) {
                            listThuocDoc.add(new Document("tenThuoc", t.getTenThuoc())
                                    .append("lieuLuong", t.getLieuLuong())
                                    .append("soLan", t.getSoLanDung())
                                    .append("soNgay", t.getSoNgayDung())
                                    .append("donGia", t.getDonGia()));
                        }
                    }
                    docDonThuoc = new Document("maDon", hs.getDonThuoc().getMaDonThuoc())
                            .append("trangThai", hs.getDonThuoc().getTrangThai())
                            .append("tongTien", hs.getDonThuoc().getTongTien())
                            .append("danhSachThuoc", listThuocDoc);
                }

                // Đóng gói hình ảnh y khoa (nếu có)
                Document docHinhAnh = null;
                if (hs.getHinhAnhYKhoa() != null) {
                    docHinhAnh = new Document("maAnh", hs.getHinhAnhYKhoa().getMaAnh())
                            .append("loaiAnh", hs.getHinhAnhYKhoa().getLoaiAnh())
                            .append("ngayChup", hs.getHinhAnhYKhoa().getNgayChup())
                            .append("file", hs.getHinhAnhYKhoa().getDuongDanFile());
                }

                String tenBN = (hs.getBenhNhan() != null) ? hs.getBenhNhan().getHoTen() : hs.getTenBN();
                String maBN = (hs.getBenhNhan() != null) ? hs.getBenhNhan().getMaNguoi() : hs.getMaBN();

                Document docHS = new Document("maHS", hs.getMaHS())
                        .append("ngayKham", hs.getNgayKham())
                        .append("maBN", maBN)
                        .append("tenBN", tenBN)
                        .append("trieuChung", hs.getTrieuChung())
                        .append("chanDoan", hs.getChanDoan())
                        .append("ketQuaXetNghiem", hs.getKetQuaXetNghiem())
                        .append("donThuoc", docDonThuoc)
                        .append("hinhAnhYKhoa", docHinhAnh);

                col.replaceOne(Filters.eq("maHS", hs.getMaHS()), docHS, new ReplaceOptions().upsert(true));
                System.out.println("-> [Cloud Mongo] Đã đồng bộ Hồ sơ khám bệnh mã: " + hs.getMaHS());
            } catch (Exception e) {
                System.err.println("Lỗi đồng bộ HS lên Mongo: " + e.getMessage());
            }
        }).start();
    }
}