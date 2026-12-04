package quanlybenhvien;

import com.mongodb.MongoClient;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.util.Arrays;
import java.util.Iterator;
import org.bson.Document;

public class ApplicationMongo {

    public static final String HOST = "localhost";
    public static final int PORT = 27017; // Cổng mặc định của MongoDB
    public static final String DB_NAME = "benhvien_anhsang"; // Tên CSDL trên MongoDB Compass

    public static void main(String[] args) {
        // 1. Khởi tạo kết nối MongoDB Client cục bộ
        MongoClient mongo = null;
        try {
            mongo = new MongoClient(HOST, PORT);
            System.out.println("✅ Đã kết nối đến MongoDB Server (localhost:27017) thành công!");

            // 2. Truy cập CSDL bệnh viện
            MongoDatabase db = mongo.getDatabase(DB_NAME);
            System.out.println("-> Đang làm việc với Cơ sở dữ liệu: [" + DB_NAME + "]");

            // 3. Thực thi các thao tác theo chuẩn đề bài
            System.out.println("\n========== 1. TẠO CÁC COLLECTION BỆNH VIỆN ==========");
            themCollection(db);
            listAllCollection(db);

            System.out.println("\n========== 2. THÊM DỮ LIỆU THỰC THỂ (INSERT) ==========");
            themDuLieuBenhVien(db);

            System.out.println("\n========== 3. CẬP NHẬT DỮ LIỆU (UPDATE) ==========");
            updateDocument(db);

            System.out.println("\n========== 4. XÓA DỮ LIỆU THỬ NGHIỆM (DELETE) ==========");
            deleteDocument(db);

            System.out.println("\n========== 5. XEM TOÀN BỘ HỒ SƠ KHÁM & ĐƠN THUỐC ==========");
            listAllDocument(db, "HoSoKhamBenh");

            System.out.println("\n🎉 HOÀN TẤT THỬ NGHIỆM MONGODB TRÊN LOCAL!");
            System.out.println("Bây giờ bạn hãy mở MongoDB Compass lên để xem dữ liệu dạng Document trực quan.");

        } catch (Exception e) {
            System.err.println("Lỗi kết nối MongoDB: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (mongo != null) {
                // Không xóa database để bạn có dữ liệu xem trên MongoDB Compass
                // mongo.dropDatabase(DB_NAME); 
            }
        }
    }

    // Liệt kê tất cả Collection trong CSDL
    public static void listAllCollection(MongoDatabase db) {
        System.out.println("--- Danh sách Collections hiện có trong CSDL: ---");
        for (String name : db.listCollectionNames()) {
            System.out.println("   + " + name);
        }
    }

    // Tạo các Collection theo đúng Thực thể trong Đề 2
    public static void themCollection(MongoDatabase db) {
        // Xóa collection cũ nếu có để nạp mới sạch sẽ
        try { db.getCollection("BenhNhan").drop(); } catch (Exception ignored) {}
        try { db.getCollection("BacSi").drop(); } catch (Exception ignored) {}
        try { db.getCollection("PhongKham").drop(); } catch (Exception ignored) {}
        try { db.getCollection("LichHen").drop(); } catch (Exception ignored) {}
        try { db.getCollection("HoSoKhamBenh").drop(); } catch (Exception ignored) {}

        db.createCollection("BenhNhan");
        db.createCollection("BacSi");
        db.createCollection("PhongKham");
        db.createCollection("LichHen");
        db.createCollection("HoSoKhamBenh");

        System.out.println("-> Đã khởi tạo các Collections: BenhNhan, BacSi, PhongKham, LichHen, HoSoKhamBenh.");
    }

    // Nạp dữ liệu các thực thể theo mô hình NoSQL Document
    public static void themDuLieuBenhVien(MongoDatabase db) {
        // 1. Thêm Bác sĩ
        MongoCollection<Document> colBacSi = db.getCollection("BacSi");
        colBacSi.insertMany(Arrays.asList(
            new Document("maBS", "BS01").append("hoTen", "Nguyễn Văn An").append("chuyenKhoa", "Nội khoa").append("trinhDo", "Tiến sĩ Y khoa").append("sdt", "0912345678"),
            new Document("maBS", "BS02").append("hoTen", "Trần Thị Mai").append("chuyenKhoa", "Tai Mũi Họng").append("trinhDo", "Thạc sĩ Bác sĩ").append("sdt", "0987654321"),
            new Document("maBS", "BS03").append("hoTen", "Trần Văn Cường").append("chuyenKhoa", "Ngoại khoa").append("trinhDo", "Bác sĩ CKII").append("sdt", "0934112233")
        ));
        System.out.println("-> Đã thêm 3 Bác sĩ vào Collection 'BacSi'.");

        // 2. Thêm Bệnh nhân
        MongoCollection<Document> colBenhNhan = db.getCollection("BenhNhan");
        colBenhNhan.insertMany(Arrays.asList(
            new Document("maBN", "BN01").append("hoTen", "Lê Hoàng Nam").append("ngaySinh", "12/04/1990").append("gioiTinh", "Nam").append("sdt", "0905112233").append("diaChi", "Hà Nội"),
            new Document("maBN", "BN02").append("hoTen", "Phạm Thu Hà").append("ngaySinh", "25/08/1995").append("gioiTinh", "Nữ").append("sdt", "0918445566").append("diaChi", "Đà Nẵng"),
            new Document("maBN", "BN03").append("hoTen", "Trần Quốc Bảo").append("ngaySinh", "05/11/1982").append("gioiTinh", "Nam").append("sdt", "0934778899").append("diaChi", "TP. Hồ Chí Minh")
        ));
        System.out.println("-> Đã thêm 3 Bệnh nhân vào Collection 'BenhNhan'.");

        // 3. Thêm Phòng khám
        MongoCollection<Document> colPhongKham = db.getCollection("PhongKham");
        colPhongKham.insertMany(Arrays.asList(
            new Document("maPhong", "PK101").append("tenPhong", "Phòng Khám Nội Tổng Quát").append("khoa", "Khoa Nội").append("trangThietBi", "Máy đo huyết áp, Ống nghe"),
            new Document("maPhong", "PK201").append("tenPhong", "Phòng Khám Tai Mũi Họng").append("khoa", "Khoa Tai Mũi Họng").append("trangThietBi", "Máy nội soi HD")
        ));

        // 4. Thêm Lịch hẹn (Quan hệ Tham chiếu mã)
        MongoCollection<Document> colLichHen = db.getCollection("LichHen");
        colLichHen.insertOne(
            new Document("maLH", "LH01")
                .append("ngayHen", "15/09/2026 08:30")
                .append("maBN", "BN01")
                .append("tenBN", "Lê Hoàng Nam")
                .append("maBS", "BS01")
                .append("tenBS", "Nguyễn Văn An")
                .append("trangThai", "Đã xác nhận")
                .append("ghiChu", "Khám sức khỏe tổng quát")
        );

        // 5. Thêm Hồ Sơ Khám Bệnh (Tận dụng sức mạnh Embedded Document của MongoDB)
        // Lồng ghép cả ĐƠN THUỐC (mảng các loại Thuốc) và HÌNH ẢNH Y KHOA bên trong 1 Document!
        MongoCollection<Document> colHoSo = db.getCollection("HoSoKhamBenh");

        Document hoSo1 = new Document("maHS", "HS01")
            .append("ngayKham", "15/09/2026")
            .append("maBN", "BN01")
            .append("tenBN", "Lê Hoàng Nam")
            .append("trieuChung", "Sốt cao, ho khan tức ngực")
            .append("chanDoan", "Viêm phế quản cấp")
            .append("phongKham", new Document("maPhong", "PK101").append("tenPhong", "Phòng Khám Nội Tổng Quát"))
            .append("ketQuaXetNghiem", "Bạch cầu tăng nhẹ (11.2 G/L), PCR âm tính")
            // Đính kèm Hình ảnh y khoa (X-quang)
            .append("hinhAnhYKhoa", new Document("maAnh", "HA01")
                .append("loaiAnh", "Ảnh chụp X-Quang Phổi")
                .append("ngayChup", "15/09/2026")
                .append("duongDanFile", "C:/Data/xquang_phoi_bn01.jpg"))
            // Kê đơn thuốc lồng ghép mảng thuốc
            .append("donThuoc", new Document("maDon", "DT01")
                .append("trangThai", "Chờ phát thuốc")
                .append("tongTien", 130000.0)
                .append("danhSachThuoc", Arrays.asList(
                    new Document("tenThuoc", "Paracetamol 500mg").append("lieuLuong", "1 viên").append("soLan", 2).append("soNgay", 5).append("donGia", 5000),
                    new Document("tenThuoc", "Amoxicillin 500mg").append("lieuLuong", "1 viên").append("soLan", 2).append("soNgay", 7).append("donGia", 10000)
                ))
            );

        colHoSo.insertOne(hoSo1);
        System.out.println("-> Đã nạp thành công Hồ sơ khám bệnh có lồng ghép Đơn thuốc và Hình ảnh y khoa vào MongoDB!");
    }

    // Cập nhật Document (Update)
    public static void updateDocument(MongoDatabase db) {
        MongoCollection<Document> collection = db.getCollection("BenhNhan");
        System.out.println("-> Đang cập nhật số điện thoại mới cho bệnh nhân 'BN01'...");

        // Cập nhật SĐT mới bằng Filters và Updates
        collection.updateMany(
            Filters.eq("maBN", "BN01"),
            Updates.set("sdt", "0999.888.777")
        );

        System.out.println("✔ Cập nhật Document thành công!");
    }

    // Xóa Document (Delete)
    public static void deleteDocument(MongoDatabase db) {
        MongoCollection<Document> collection = db.getCollection("BenhNhan");
        System.out.println("-> Đang xóa bệnh nhân 'BN03' khỏi hệ thống...");

        collection.deleteMany(Filters.eq("maBN", "BN03"));
        System.out.println("✔ Đã xóa Document 'BN03' thành công!");
    }

    // In toàn bộ Document trong 1 Collection ra màn hình Console
    public static void listAllDocument(MongoDatabase db, String colname) {
        MongoCollection<Document> collection = db.getCollection(colname);
        System.out.println("--- Danh sách Documents trong Collection <" + colname + ">: ---");

        FindIterable<Document> iterDoc = collection.find();
        Iterator<Document> iter = iterDoc.iterator();
        int stt = 1;

        while (iter.hasNext()) {
            System.out.println("[" + stt + "] " + iter.next().toJson());
            stt++;
        }
    }
}