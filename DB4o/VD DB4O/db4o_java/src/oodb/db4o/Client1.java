/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package oodb.db4o;

/**
 *
 * @author turni
 */
import oodb.model.Nguoi;
import oodb.model.KhoaHoc;
import oodb.model.SinhVien;
import oodb.model.GiaoVien;

import java.util.List;
import com.db4o.query.Query;

public class Client1 {
    
    private StorageManager storMgr;

    StorageManager storageManager() {
        return storMgr;
    }

    void setStorageManager(final StorageManager manager) {
        storMgr = manager;
    }
        
    public static void main(final String[] args) {
        new Client1().run();
    }

    private void run() {
        
        System.out.println("> Khoi dong va tao CSDL Client1");
        
        setStorageManager(new StorageManager("client1"));
        System.out.println("> client1: Them vao CSDL Client1 ...");
        insertData();
        System.out.println("> client1: Nhap du lieu xong!");

        System.out.println("> client1: Thuc hien truy van CSDL ...");
        executeQueries();
        System.out.println("> client1: Truy van xong!");

        System.out.println("> client1: Gui du lieu len Server ...");
        storageManager().sendToServer();
        System.out.println("> client1: Hoan thanh sao chep du lieu!");

        System.out.println("> Dang dong ket noi client1");
        //storageManager().deleteClientDB();
    }

    private void insertData() {
        storageManager().beginTransaction();

        GiaoVien gv1 = new GiaoVien("Hoang Thanh Tung", 4000);
        GiaoVien gv2 = new GiaoVien("Nguyen Thi Ngoc", 5200);
        GiaoVien gv3 = new GiaoVien("Dang Huu Thinh", 4000);
        GiaoVien gv4 = new GiaoVien("Tran Phuong Dung", 5200);

        storageManager().storeObject(gv1);
        storageManager().storeObject(gv2);
        storageManager().storeObject(gv3);
        storageManager().storeObject(gv4);

        SinhVien sv1 = new SinhVien("Bui Thi Lan Anh", 11);
        SinhVien sv2 = new SinhVien("Bui Van Quan", 2);
        SinhVien sv3 = new SinhVien("Bui Van Quang", 31);
        SinhVien sv4 = new SinhVien("Bui Van Quan", 14);

        storageManager().storeObject(sv1);
        storageManager().storeObject(sv2);
        storageManager().storeObject(sv3);
        storageManager().storeObject(sv4);

        KhoaHoc kh101 = new KhoaHoc(gv1, "OODB");
        KhoaHoc kh102 = new KhoaHoc(gv2, "Mang co ban");

        kh101.themSinhVien(sv2, sv4);
        kh102.themSinhVien(sv1, sv2, sv3);

        storageManager().storeObject(kh101);
        storageManager().storeObject(kh102);

        storageManager().commitTransaction();
        storageManager().closeClientDB();
    }
    
    void executeQueries() {
        storMgr.openClientDB();
        storMgr.beginTransaction();
        
        queryDanhSachNguoi();
        queryKhoahocTheoGiaovien("Hoang Thanh Tung");
        queryKhoahocTheoGiaovienSinhVien("Hoang Thanh Tung", "Bui Van Quan");
        queryGiaovienDaySinhvien("Bui Van Quan");

        storMgr.commitTransaction();
    }
     
    public void listResult(List<?> result){
        System.out.println(result.size());
        for (Object o : result) {
            System.out.println(o);
        }
    }
    
    public void queryDanhSachNguoi(){
        List<Nguoi> dsNguoi = storMgr.layDoiTuongMau(Nguoi.class);
        System.out.println(">> Lay danh sach Nguoi: " + dsNguoi.size());
        listResult(dsNguoi);
    }
    
    public void queryKhoahocTheoGiaovien(final String gv){
        Query query = storMgr.queryData();
        query.constrain(KhoaHoc.class);
        query.descend("_giaovien").descend("_ten").constrain(gv);
        List<KhoaHoc> result = storMgr.resultQuery(query);
        System.out.println(">> Lay danh sach KhoaHoc theo GiaoVien: " + gv +
                ",KQ: " + result.size());
        listResult(result);
    }
    
    public void queryKhoahocTheoGiaovienSinhVien(
            final String gv, final String sv){
        Query query = storMgr.queryData();
        query.constrain(KhoaHoc.class);
        query.descend("_giaovien").descend("_ten").constrain(gv);
        query.descend("_sinhvien_n").descend("_ten").constrain(sv);
        List<KhoaHoc> result = storMgr.resultQuery(query);

        System.out.println(">> Lay danh sach khoa hoc co GiaoVien: " + gv
                + " va SinhVien: " + sv + ", KQ: "
                + result.size());
        listResult(result);
    }
    
    public void queryGiaovienDaySinhvien(final String sv) {
        Query query = storMgr.queryData();
        query.constrain(KhoaHoc.class);
        query.descend("_sinhvien_n").descend("_ten").constrain(sv);
        Query gvQuery = query.descend("_giaovien");
        List<GiaoVien> result = storMgr.resultQuery(gvQuery);

        System.out.println(">> Lay danh sach GiaoVien day SinhVien: " + sv
                + ", KQ: " + result.size());
        listResult(result);
    }
    
}
