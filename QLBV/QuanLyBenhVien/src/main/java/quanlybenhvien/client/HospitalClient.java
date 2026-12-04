package quanlybenhvien.client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import quanlybenhvien.model.*;

public class HospitalClient {
    private String host;
    private int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public HospitalClient(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    private Object sendRequest(Request request) {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(request);
            out.flush();
            return in.readObject();

        } catch (Exception e) {
            System.err.println("Lỗi kết nối Server: " + e.getMessage());
            return null;
        }
    }

    // ================= 1. QUẢN LÝ BỆNH NHÂN =================
    @SuppressWarnings("unchecked")
    public List<BenhNhan> getAllBenhNhan() {
        return (List<BenhNhan>) sendRequest(new Request("GET_ALL_BENHNHAN", null));
    }

    public boolean addBenhNhan(BenhNhan bn) {
        return "SUCCESS".equals(sendRequest(new Request("ADD_BENHNHAN", bn)));
    }

    public boolean updateBenhNhan(BenhNhan bn) {
        return "SUCCESS".equals(sendRequest(new Request("UPDATE_BENHNHAN", bn)));
    }

    public boolean deleteBenhNhan(String maBN) {
        return "SUCCESS".equals(sendRequest(new Request("DELETE_BENHNHAN", maBN)));
    }

    // ================= 2. QUẢN LÝ BÁC SĨ (CHO ADMIN & LOGIN) =================
    @SuppressWarnings("unchecked")
    public List<BacSi> getAllBacSi() {
        return (List<BacSi>) sendRequest(new Request("GET_ALL_BACSI", null));
    }
    
    public boolean addBacSi(BacSi bs) {
        return "SUCCESS".equals(sendRequest(new Request("ADD_BACSI", bs)));
    }

    public boolean updateBacSi(BacSi bs) {
        return "SUCCESS".equals(sendRequest(new Request("UPDATE_BACSI", bs)));
    }

    public boolean deleteBacSi(String maBS) {
        return "SUCCESS".equals(sendRequest(new Request("DELETE_BACSI", maBS)));
    }

    // ================= 3. QUẢN LÝ LỊCH HẸN =================
    @SuppressWarnings("unchecked")
    public List<LichHen> getAllLichHen() {
        return (List<LichHen>) sendRequest(new Request("GET_ALL_LICHHEN", null));
    }

    public boolean addLichHen(LichHen lh) {
        return "SUCCESS".equals(sendRequest(new Request("ADD_LICHHEN", lh)));
    }

    public boolean deleteLichHen(String maLichHen) {
        return "SUCCESS".equals(sendRequest(new Request("DELETE_LICHHEN", maLichHen)));
    }

    // ================= 4. HỒ SƠ KHÁM BỆNH =================
    public boolean saveHoSoKham(HoSoKhamBenh hoSo) {
        return "SUCCESS".equals(sendRequest(new Request("SAVE_HOSOKHAM", hoSo)));
    }

    public boolean updateHoSoKham(HoSoKhamBenh hoSo) {
        return "SUCCESS".equals(sendRequest(new Request("UPDATE_HOSOKHAM", hoSo)));
    }

    @SuppressWarnings("unchecked")
    public List<HoSoKhamBenh> getAllHoSoKham() {
        return (List<HoSoKhamBenh>) sendRequest(new Request("GET_ALL_HOSOKHAM", null));
    }

    // ================= 5. ĐƠN THUỐC & HÓA ĐƠN =================
    @SuppressWarnings("unchecked")
    public List<DonThuoc> getAllDonThuoc() {
        return (List<DonThuoc>) sendRequest(new Request("GET_ALL_DONTHUOC", null));
    }

    public boolean addDonThuoc(DonThuoc dt) {
        return "SUCCESS".equals(sendRequest(new Request("ADD_DONTHUOC", dt)));
    }

    public boolean updateDonThuoc(DonThuoc dt) {
        return "SUCCESS".equals(sendRequest(new Request("UPDATE_DONTHUOC", dt)));
    }

    public boolean deleteDonThuoc(String maDonThuoc) {
        return "SUCCESS".equals(sendRequest(new Request("DELETE_DONTHUOC", maDonThuoc)));
    }

    public boolean addHoaDon(HoaDon hd) {
        return "SUCCESS".equals(sendRequest(new Request("ADD_HOADON", hd)));
    }

    public boolean deleteHoaDon(String maHoaDon) {
        return "SUCCESS".equals(sendRequest(new Request("DELETE_HOADON", maHoaDon)));
    }

    @SuppressWarnings("unchecked")
    public List<HoaDon> getAllHoaDon() {
        return (List<HoaDon>) sendRequest(new Request("GET_ALL_HOADON", null));
    }
    
    public void closeConnection() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.println("-> Đã đóng kết nối Socket Client an toàn.");
        } catch (Exception e) {
            System.err.println("Lỗi khi đóng kết nối: " + e.getMessage());
        }
    }
}