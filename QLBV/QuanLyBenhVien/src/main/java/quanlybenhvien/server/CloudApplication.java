package quanlybenhvien.server;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import java.util.Arrays;
import org.bson.Document;

public class CloudApplication {

    // CHUỖI KẾT NỐI CLOUD MONGODB ATLAS CHÍNH XÁC CỦA BẠN:
    public static final String CLOUD_URI = "mongodb+srv://haosu18012004_db_user:Admin123456@cluster0.b7ok1rc.mongodb.net/benhvien_anhsang?retryWrites=true&w=majority";
    public static final String DB_NAME = "benhvien_anhsang";

    public static void main(String[] args) {
        System.out.println("Đang kết nối tới máy chủ Cloud MongoDB Atlas...");
        try {
            MongoClientURI uri = new MongoClientURI(CLOUD_URI);
            MongoClient mongoClient = new MongoClient(uri);

            MongoDatabase db = mongoClient.getDatabase(DB_NAME);
            System.out.println("✅ KẾT NỐI CLOUD THÀNH CÔNG TỚI CSDL: " + DB_NAME);

            // 1. ĐẨY BÁC SĨ LÊN CLOUD
            MongoCollection<Document> colBacSi = db.getCollection("BacSi");
            colBacSi.drop(); // Xóa dữ liệu cũ để nạp mới
            colBacSi.insertMany(Arrays.asList(
                new Document("maBS", "BS01").append("hoTen", "Nguyễn Văn An").append("chuyenKhoa", "Nội khoa").append("trinhDo", "Tiến sĩ Y khoa").append("sdt", "0912345678"),
                new Document("maBS", "BS02").append("hoTen", "Trần Thị Mai").append("chuyenKhoa", "Tai Mũi Họng").append("trinhDo", "Thạc sĩ Bác sĩ").append("sdt", "0987654321")
            ));
            System.out.println("-> [1/3] Đã nạp danh sách Bác sĩ lên Cloud!");

            // 2. ĐẨY BỆNH NHÂN LÊN CLOUD
            MongoCollection<Document> colBenhNhan = db.getCollection("BenhNhan");
            colBenhNhan.drop();
            colBenhNhan.insertMany(Arrays.asList(
                new Document("maBN", "BN01").append("hoTen", "Lê Hoàng Nam").append("sdt", "0905112233").append("diaChi", "Hà Nội"),
                new Document("maBN", "BN02").append("hoTen", "Phạm Thu Hà").append("sdt", "0918445566").append("diaChi", "Đà Nẵng")
            ));
            System.out.println("-> [2/3] Đã nạp danh sách Bệnh nhân lên Cloud!");

            // 3. ĐẨY HỒ SƠ KHÁM + ĐƠN THUỐC + ẢNH X-QUANG LÊN CLOUD
            MongoCollection<Document> colHoSo = db.getCollection("HoSoKhamBenh");
            colHoSo.drop();
            Document hs1 = new Document("maHS", "HS01")
                .append("maBN", "BN01")
                .append("tenBN", "Lê Hoàng Nam")
                .append("chanDoan", "Viêm phế quản cấp")
                .append("ketQuaXetNghiem", "Bạch cầu tăng nhẹ (11.2 G/L)")
                .append("hinhAnhYKhoa", new Document("loaiAnh", "Ảnh X-Quang Phổi").append("file", "xquang_phoi_bn01.jpg"))
                .append("donThuoc", new Document("maDon", "DT01").append("trangThai", "Chờ phát thuốc")
                    .append("danhSachThuoc", Arrays.asList(
                        new Document("tenThuoc", "Paracetamol 500mg").append("sl", 10).append("donGia", 5000),
                        new Document("tenThuoc", "Amoxicillin 500mg").append("sl", 14).append("donGia", 10000)
                    ))
                );
            colHoSo.insertOne(hs1);
            System.out.println("-> [3/3] Đã nạp Hồ sơ khám bệnh có lồng ghép Đơn thuốc và Hình ảnh y khoa lên Cloud!");

            System.out.println("\n🎉 HOÀN TẤT ĐƯA DỮ LIỆU LÊN CLOUD MONGODB ATLAS!");

        } catch (Exception e) {
            System.err.println("Lỗi kết nối Cloud: " + e.getMessage());
            e.printStackTrace();
        }
    }
}