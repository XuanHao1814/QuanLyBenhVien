package quanlybenhvien.server;

import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import com.db4o.ObjectSet;
import com.db4o.config.EmbeddedConfiguration;
import com.db4o.query.Predicate;
import java.util.ArrayList;
import java.util.List;
import quanlybenhvien.model.*;

public class DB4OManager {
    private static final String DB_FILE = "benhvien.db4o";

    // Khởi tạo CSDL với Activation/Update Depth để load đầy đủ object con
    private synchronized ObjectContainer getDb() {
        EmbeddedConfiguration config = Db4oEmbedded.newConfiguration();
        config.common().activationDepth(3);
        config.common().updateDepth(3);
        return Db4oEmbedded.openFile(config, DB_FILE);
    }

    // --- PHƯƠNG THỨC CHUNG ---
    
    public synchronized void save(Object obj) {
        ObjectContainer db = getDb();
        try {
            db.store(obj);
        } finally {
            db.close();
        }
    }

    public synchronized <T> List<T> getAll(Class<T> clazz) {
        ObjectContainer db = getDb();
        List<T> list = new ArrayList<>();
        try {
            ObjectSet<T> result = db.query(clazz);
            for (T obj : result) {
                list.add(obj);
            }
        } finally {
            db.close();
        }
        return list;
    }

    // --- QUẢN LÝ BỆNH NHÂN ---

    public synchronized void saveOrUpdateBenhNhan(BenhNhan bn) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<BenhNhan> result = db.query(new Predicate<BenhNhan>() {
                @Override
                public boolean match(BenhNhan item) {
                    return item.getMaNguoi() != null && item.getMaNguoi().equalsIgnoreCase(bn.getMaNguoi());
                }
            });

            if (!result.isEmpty()) {
                BenhNhan exist = result.next();
                exist.setHoTen(bn.getHoTen());
                exist.setNgaySinh(bn.getNgaySinh());
                exist.setGioiTinh(bn.getGioiTinh());
                exist.setSoDienThoai(bn.getSoDienThoai());
                exist.setDiaChi(bn.getDiaChi());
                db.store(exist);
            } else {
                db.store(bn);
            }
        } finally {
            db.close();
        }
    }

    public synchronized BenhNhan findBenhNhanByMa(String maBN) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<BenhNhan> result = db.query(BenhNhan.class);
            for (BenhNhan bn : result) {
                if (bn.getMaNguoi() != null && bn.getMaNguoi().equalsIgnoreCase(maBN)) {
                    return bn;
                }
            }
        } finally {
            db.close();
        }
        return null;
    }

    public synchronized boolean deleteBenhNhan(String maBN) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<BenhNhan> result = db.query(BenhNhan.class);
            for (BenhNhan bn : result) {
                if (bn.getMaNguoi() != null && bn.getMaNguoi().equalsIgnoreCase(maBN)) {
                    db.delete(bn);
                    return true;
                }
            }
        } finally {
            db.close();
        }
        return false;
    }

    // --- QUẢN LÝ BÁC SĨ ---

    public synchronized void saveOrUpdateBacSi(BacSi bs) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<BacSi> result = db.query(new Predicate<BacSi>() {
                @Override
                public boolean match(BacSi item) {
                    return item.getMaNguoi() != null && item.getMaNguoi().equalsIgnoreCase(bs.getMaNguoi());
                }
            });

            if (!result.isEmpty()) {
                BacSi exist = result.next();
                exist.setHoTen(bs.getHoTen());
                exist.setNgaySinh(bs.getNgaySinh());
                exist.setGioiTinh(bs.getGioiTinh());
                exist.setSoDienThoai(bs.getSoDienThoai());
                exist.setDiaChi(bs.getDiaChi());
                exist.setChuyenKhoa(bs.getChuyenKhoa());
                exist.setTrinhDo(bs.getTrinhDo());
                exist.setTenTaiKhoan(bs.getTenTaiKhoan());
                if (bs.getMatKhau() != null && !bs.getMatKhau().isEmpty()) {
                    exist.setMatKhau(bs.getMatKhau());
                }
                db.store(exist);
            } else {
                db.store(bs);
            }
        } finally {
            db.close();
        }
    }

    public synchronized boolean deleteBacSi(String maBS) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<BacSi> result = db.query(BacSi.class);
            for (BacSi bs : result) {
                if (bs.getMaNguoi() != null && bs.getMaNguoi().equalsIgnoreCase(maBS)) {
                    db.delete(bs);
                    return true;
                }
            }
        } finally {
            db.close();
        }
        return false;
    }

    // --- QUẢN LÝ LỊCH HẸN (ĐÃ XỬ LÝ LỖI TRÙNG BÁC SĨ/BỆNH NHÂN) ---

    public synchronized void saveOrUpdateLichHen(LichHen lh) {
        ObjectContainer db = getDb();
        try {
            // Ánh xạ lại Bệnh nhân thực sự trong DB
            if (lh.getBenhNhan() != null && lh.getBenhNhan().getMaNguoi() != null) {
                ObjectSet<BenhNhan> resultBN = db.query(new Predicate<BenhNhan>() {
                    @Override
                    public boolean match(BenhNhan item) {
                        return item.getMaNguoi() != null && item.getMaNguoi().equalsIgnoreCase(lh.getBenhNhan().getMaNguoi());
                    }
                });
                if (!resultBN.isEmpty()) {
                    lh.setBenhNhan(resultBN.next());
                }
            }

            // Ánh xạ lại Bác sĩ thực sự trong DB
            if (lh.getBacSi() != null && lh.getBacSi().getMaNguoi() != null) {
                ObjectSet<BacSi> resultBS = db.query(new Predicate<BacSi>() {
                    @Override
                    public boolean match(BacSi item) {
                        return item.getMaNguoi() != null && item.getMaNguoi().equalsIgnoreCase(lh.getBacSi().getMaNguoi());
                    }
                });
                if (!resultBS.isEmpty()) {
                    lh.setBacSi(resultBS.next());
                }
            }

            // Kiểm tra cập nhật hoặc thêm mới Lịch hẹn
            ObjectSet<LichHen> resultLH = db.query(new Predicate<LichHen>() {
                @Override
                public boolean match(LichHen item) {
                    return item.getMaLichHen() != null && item.getMaLichHen().equalsIgnoreCase(lh.getMaLichHen());
                }
            });

            if (!resultLH.isEmpty()) {
                LichHen exist = resultLH.next();
                exist.setNgayHen(lh.getNgayHen());
                exist.setBenhNhan(lh.getBenhNhan());
                exist.setBacSi(lh.getBacSi());
                exist.setGhiChu(lh.getGhiChu());
                db.store(exist);
            } else {
                db.store(lh);
            }
        } finally {
            db.close();
        }
    }

    public synchronized List<LichHen> getAllLichHen() {
        ObjectContainer db = getDb();
        List<LichHen> list = new ArrayList<>();
        try {
            ObjectSet<LichHen> result = db.query(LichHen.class);
            for (LichHen lh : result) {
                list.add(lh);
            }
        } finally {
            db.close();
        }
        return list;
    }

    public synchronized boolean deleteLichHen(String maLH) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<LichHen> result = db.query(LichHen.class);
            for (LichHen lh : result) {
                if (lh.getMaLichHen() != null && lh.getMaLichHen().equalsIgnoreCase(maLH)) {
                    db.delete(lh);
                    return true;
                }
            }
        } finally {
            db.close();
        }
        return false;
    }

    // --- QUẢN LÝ HỒ SƠ KHÁM ---

 
    public synchronized void saveHoSoKham(HoSoKhamBenh hs) {
        ObjectContainer db = getDb();
        try {
            // 1. Ánh xạ Bệnh nhân an toàn (kiểm tra null tránh lỗi văng)
            if (hs.getBenhNhan() != null && hs.getBenhNhan().getMaNguoi() != null) {
                ObjectSet<BenhNhan> result = db.query(BenhNhan.class);
                for (BenhNhan bn : result) {
                    if (bn.getMaNguoi() != null && bn.getMaNguoi().equalsIgnoreCase(hs.getBenhNhan().getMaNguoi())) {
                        hs.setBenhNhan(bn);
                        break;
                    }
                }
            }

            // 2. Lưu hoặc Cập nhật Hồ sơ khám
            ObjectSet<HoSoKhamBenh> resultHS = db.query(new Predicate<HoSoKhamBenh>() {
                @Override
                public boolean match(HoSoKhamBenh item) {
                    return item.getMaHS() != null && item.getMaHS().equalsIgnoreCase(hs.getMaHS());
                }
            });

            if (!resultHS.isEmpty()) {
                HoSoKhamBenh exist = resultHS.next();
                exist.setNgayKham(hs.getNgayKham());
                exist.setTrieuChung(hs.getTrieuChung());
                exist.setChanDoan(hs.getChanDoan());
                exist.setPhongKham(hs.getPhongKham());
                exist.setDonThuoc(hs.getDonThuoc());
                exist.setBenhNhan(hs.getBenhNhan());
                exist.setKetQuaXetNghiem(hs.getKetQuaXetNghiem());
                exist.setHinhAnhYKhoa(hs.getHinhAnhYKhoa());
                db.store(exist);
            } else {
                db.store(hs);
            }

            // 3. Đảm bảo Đơn thuốc bên trong cũng được lưu độc lập cho phân hệ Nhà thuốc
            if (hs.getDonThuoc() != null) {
                db.store(hs.getDonThuoc());
            }

            db.commit(); // Ghi chắc chắn xuống đĩa
            System.out.println("-> Server: Da luu Ho So & Don Thuoc vao DB4O thanh cong!");

        } catch (Exception e) {
            System.err.println("Loi trong saveHoSoKham: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
    }
    // --- QUẢN LÝ ĐƠN THUỐC ---

    public synchronized void saveOrUpdateDonThuoc(DonThuoc dt) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<DonThuoc> result = db.query(new Predicate<DonThuoc>() {
                @Override
                public boolean match(DonThuoc item) {
                    return item.getMaDonThuoc() != null && item.getMaDonThuoc().equalsIgnoreCase(dt.getMaDonThuoc());
                }
            });

            if (!result.isEmpty()) {
                DonThuoc exist = result.next();
                exist.setMaBN(dt.getMaBN());
                exist.setTenBN(dt.getTenBN());
                exist.setChuanDoan(dt.getChuanDoan());
                exist.setTrangThai(dt.getTrangThai());
                exist.setTongTien(dt.getTongTien());
                exist.setDanhSachThuoc(dt.getDanhSachThuoc());
                db.store(exist);
            } else {
                db.store(dt);
            }
        } finally {
            db.close();
        }
    }

    public synchronized boolean deleteDonThuoc(String maDonThuoc) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<DonThuoc> result = db.query(DonThuoc.class);
            for (DonThuoc dt : result) {
                if (dt.getMaDonThuoc() != null && dt.getMaDonThuoc().equalsIgnoreCase(maDonThuoc)) {
                    db.delete(dt);
                    return true;
                }
            }
        } finally {
            db.close();
        }
        return false;
    }

    // --- QUẢN LÝ HÓA ĐƠN ---

    public synchronized void saveOrUpdateHoaDon(HoaDon hd) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<HoaDon> result = db.query(new Predicate<HoaDon>() {
                @Override
                public boolean match(HoaDon item) {
                    return item.getMaHoaDon() != null && item.getMaHoaDon().equalsIgnoreCase(hd.getMaHoaDon());
                }
            });

            if (!result.isEmpty()) {
                HoaDon exist = result.next();
                exist.setMaDonThuoc(hd.getMaDonThuoc());
                exist.setTienKham(hd.getTienKham());
                exist.setTienThuoc(hd.getTienThuoc());
                exist.setNgayThanhToan(hd.getNgayThanhToan());
                exist.setTrangThai(hd.getTrangThai());
                db.store(exist);
            } else {
                db.store(hd);
            }
        } finally {
            db.close();
        }
    }

    public synchronized boolean deleteHoaDon(String maHoaDon) {
        ObjectContainer db = getDb();
        try {
            ObjectSet<HoaDon> result = db.query(HoaDon.class);
            for (HoaDon hd : result) {
                if (hd.getMaHoaDon() != null && hd.getMaHoaDon().equalsIgnoreCase(maHoaDon)) {
                    db.delete(hd);
                    return true;
                }
            }
        } finally {
            db.close();
        }
        return false;
    }
}