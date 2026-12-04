package quanlybenhvien.server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import quanlybenhvien.model.*;

public class HospitalServer {
    private static final int PORT = 8888;
    private static DB4OManager dbManager = new DB4OManager();
    private static DatabaseManager mongoCloud = new DatabaseManager(); // Kết nối tới MongoDB Atlas Cloud

    public static void main(String[] args) {
        System.out.println("=== HOSPITAL SERVER STARTED AT PORT " + PORT + " ===");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket, dbManager)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        private DB4OManager dbManager;

        public ClientHandler(Socket socket, DB4OManager dbManager) {
            this.socket = socket;
            this.dbManager = dbManager;
        }

        @Override
        public void run() {
            try (
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ) {
                Object obj = in.readObject();
                if (obj instanceof Request) {
                    Request request = (Request) obj;
                    
                    switch (request.getAction()) {
                        // ================= 1. QUẢN LÝ BỆNH NHÂN =================
                        case "GET_ALL_BENHNHAN":
                            out.writeObject(dbManager.getAll(BenhNhan.class));
                            break;
                        case "ADD_BENHNHAN":
                        case "UPDATE_BENHNHAN":
                            BenhNhan bn = (BenhNhan) request.getData();
                            dbManager.saveOrUpdateBenhNhan(bn);
                            mongoCloud.syncBenhNhan(bn); // 👈 ĐỒNG BỘ BỆNH NHÂN LÊN MONGODB ATLAS CLOUD
                            out.writeObject("SUCCESS");
                            break;
                        case "DELETE_BENHNHAN":
                            out.writeObject(dbManager.deleteBenhNhan((String) request.getData()) ? "SUCCESS" : "FAILED");
                            break;

                        // ================= 2. QUẢN LÝ BÁC SĨ (ADMIN & LOGIN) =================
                        case "GET_ALL_BACSI":
                            List<BacSi> dsBS = dbManager.getAll(BacSi.class);
                            out.writeObject(dsBS != null ? dsBS : new ArrayList<BacSi>());
                            break;
                        case "ADD_BACSI":
                        case "UPDATE_BACSI":
                            BacSi bs = (BacSi) request.getData();
                            dbManager.saveOrUpdateBacSi(bs);
                            mongoCloud.syncBacSi(bs); // 👈 ĐỒNG BỘ BÁC SĨ LÊN MONGODB ATLAS CLOUD
                            out.writeObject("SUCCESS");
                            break;
                        case "DELETE_BACSI":
                            out.writeObject(dbManager.deleteBacSi((String) request.getData()) ? "SUCCESS" : "FAILED");
                            break;

                        // ================= 3. QUẢN LÝ LỊCH HẸN =================
                        case "GET_ALL_LICHHEN":
                            out.writeObject(dbManager.getAll(LichHen.class));
                            break;
                        case "ADD_LICHHEN":
                        case "UPDATE_LICHHEN":
                            dbManager.saveOrUpdateLichHen((LichHen) request.getData());
                            out.writeObject("SUCCESS");
                            break;
                        case "DELETE_LICHHEN":
                            out.writeObject(dbManager.deleteLichHen((String) request.getData()) ? "SUCCESS" : "FAILED");
                            break;

                        // ================= 4. HỒ SƠ KHÁM, ĐƠN THUỐC & XÉT NGHIỆM =================
                        case "GET_ALL_HOSOKHAMBENH":
                        case "GET_ALL_HOSOKHAM":
                            out.writeObject(dbManager.getAll(HoSoKhamBenh.class));
                            break;
                        case "ADD_HOSOKHAMBENH":
                        case "SAVE_HOSOKHAM":
                        case "UPDATE_HOSOKHAM":
                            HoSoKhamBenh hs = (HoSoKhamBenh) request.getData();
                            dbManager.saveHoSoKham(hs);
                            mongoCloud.syncHoSoKham(hs); // 👈 ĐỒNG BỘ HỒ SƠ + ĐƠN THUỐC + ẢNH Y KHOA LÊN CLOUD
                            out.writeObject("SUCCESS");
                            break;

                        // ================= 5. ĐƠN THUỐC =================
                        case "GET_ALL_DONTHUOC":
                            List<DonThuoc> dsDonThuoc = dbManager.getAll(DonThuoc.class);
                            out.writeObject(dsDonThuoc != null ? dsDonThuoc : new ArrayList<DonThuoc>());
                            break;
                        case "ADD_DONTHUOC":
                        case "UPDATE_DONTHUOC":
                            dbManager.saveOrUpdateDonThuoc((DonThuoc) request.getData());
                            out.writeObject("SUCCESS");
                            break;
                        case "DELETE_DONTHUOC":
                            out.writeObject(dbManager.deleteDonThuoc((String) request.getData()) ? "SUCCESS" : "FAILED");
                            break;

                        // ================= 6. HÓA ĐƠN =================
                        case "GET_ALL_HOADON":
                            List<HoaDon> dsHoaDon = dbManager.getAll(HoaDon.class);
                            out.writeObject(dsHoaDon != null ? dsHoaDon : new ArrayList<HoaDon>());
                            break;
                        case "ADD_HOADON":
                            dbManager.saveOrUpdateHoaDon((HoaDon) request.getData());
                            out.writeObject("SUCCESS");
                            break;
                        case "DELETE_HOADON":
                            out.writeObject(dbManager.deleteHoaDon((String) request.getData()) ? "SUCCESS" : "FAILED");
                            break;

                        default:
                            out.writeObject("UNKNOWN_ACTION");
                            break;
                    }
                    out.flush();
                }
            } catch (Exception e) {
                System.err.println("===> LỖI THẬT TẠI SERVER:");
                e.printStackTrace();
            }
        }
    }
}