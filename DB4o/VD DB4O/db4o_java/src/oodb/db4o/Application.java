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
import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import com.db4o.ObjectSet;
import com.db4o.query.Query;
import com.db4o.config.EmbeddedConfiguration;
import com.db4o.query.Constraint;
import com.db4o.query.Predicate;
import com.db4o.query.QueryComparator;

import java.util.List;
import java.io.File;

import oodb.model.GiaoVien;
import oodb.model.SinhVien;
import oodb.model.KhoaHoc;

public class Application {
    final static String DB_FILE = "basic_java.db4o";
    
    public static void main(final String[] args) {
        //Open database
        ObjectContainer db = Db4oEmbedded.openFile(Db4oEmbedded.
                newConfiguration(), DB_FILE);
        try {
            storeObject(db);  //run one time          
            queryDanhSachSinhVien(db);
            //queryDanhSachKhoaHoc(db);
            //qbeSinhVienTheoTen(db);
            //nqSinhVienTheoMaSV(db);
            //nqSinhVienNhieuDieuKien(db);
            //nqSinhVienDieuKienTuyY(db);
            //sodaSinhVienTheoTen(db);
            //sodaSinhVienBoQuaMaSV(db);
            //sodaSinhVienNhieuRangBuoc(db);
            //updateSinhVien(db);
            //deleteSinhVienTheoTen(db);
            storeObjectCommitRollback(db);
        } finally {
            db.close();
            new File(Application.DB_FILE).delete();
        }
        
    }
    public static void storeObject(ObjectContainer db){
        GiaoVien gv1 = new GiaoVien("Hoang Thanh Tung", 4000);
        GiaoVien gv2 = new GiaoVien("Nguyen Thi Ngoc", 5200);
        GiaoVien gv3 = new GiaoVien("Dang Huu Thinh", 4000);
        GiaoVien gv4 = new GiaoVien("Tran Phuong Dung", 5200);

        //Store object in database
        db.store(gv1);
        db.store(gv2);
        db.store(gv3);
        db.store(gv4);

        SinhVien sv1 = new SinhVien("Bui Thi Lan Anh", 11);
        SinhVien sv2 = new SinhVien("Bui Van Quan", 2);
        SinhVien sv3 = new SinhVien("Bui Van Quang", 31);
        SinhVien sv4 = new SinhVien("Bui Van Quan", 14);
      
        db.store(sv1);
        db.store(sv2);
        db.store(sv3);
        db.store(sv4);

        KhoaHoc kh101 = new KhoaHoc(gv1, "OODB");
        KhoaHoc kh102 = new KhoaHoc(gv2, "Mang co ban");

        kh101.themSinhVien(sv2);
        kh102.themSinhVien(sv1, sv2);

        db.store(kh101);
        db.store(kh102);
    }
    
    public static void listResult(List<?> result){
        System.out.println(result.size());
        for (Object o : result) {
            System.out.println(o);
        }
    }
    
    public static void storeObjectCommitRollback(ObjectContainer db){
        SinhVien testsv = new SinhVien("Nguyen Thuy Ngoc", 141);
        db.store(testsv);
        db.commit();
        
        ObjectSet result1 = db.queryByExample(SinhVien.class);
        listResult(result1);
        
        GiaoVien testgv = new GiaoVien("Luu Xuan Ha", 4000);
        KhoaHoc testkh = new KhoaHoc(testgv, "D D D");
        db.store(testkh);
        db.rollback();
        ObjectSet result2 = db.queryByExample(GiaoVien.class);
        listResult(result2);
        ObjectSet result3 = db.queryByExample(KhoaHoc.class);
        listResult(result3);
    }
    
    
    //QBE
    public static void qbeSinhVienTheoTen(ObjectContainer db){
        SinhVien proto = new SinhVien("Bui Van Quan", 0);
        ObjectSet result = db.queryByExample(proto);
        listResult(result);
    }
    
    public static void queryDanhSachSinhVien(ObjectContainer db){
        ObjectSet result = db.queryByExample(SinhVien.class);
        listResult(result);
    }
    
    public static void queryDanhSachKhoaHoc(ObjectContainer db){
        ObjectSet result = db.queryByExample(KhoaHoc.class);
        listResult(result);
    }
    
    //Native Queries
    public static void nqSinhVienTheoMaSV(ObjectContainer db){
        List <SinhVien> sv_n = db.query(new Predicate<SinhVien>(){
            public boolean match(SinhVien sv){
                return sv.layMSV()== 3;
            }
        });
        listResult(sv_n);
    }
    public static void nqSinhVienNhieuDieuKien(ObjectContainer db){
        List <SinhVien> sv_n = db.query(new Predicate<SinhVien>(){
            public boolean match(SinhVien sv){
                return sv.layMSV() > 0 
                        && sv.layMSV() < 10
                        || sv.layTen().equals("Bui Van Quan");
            }
        });
        listResult(sv_n);
    }
    public static void nqSinhVienDieuKienTuyY(ObjectContainer db){
        final int[] ds_thi = {1,10};
        List <SinhVien> sv_n = db.query(new Predicate<SinhVien>(){
            public boolean match(SinhVien sv){
                for(int i : ds_thi ){
                    if(sv.layMSV() == i){
                        return true;
                    }
                }
                return sv.layTen().endsWith("Quan");
            }
        });
        listResult(sv_n);
    }
    
    //SODA Query
    public static void sodaSinhVienTheoTen(ObjectContainer db){
        Query query = db.query();
        query.constrain(SinhVien.class);
        query.descend("_ten").constrain("Bui Van Quan");
        ObjectSet result = query.execute();
        listResult(result);
    }
    public static void sodaSinhVienBoQuaMaSV(ObjectContainer db){
        Query query = db.query();
        query.constrain(SinhVien.class);
        query.descend("_msv").constrain(2).not();
        ObjectSet result = query.execute();
        listResult(result);
    }
    public static void sodaSinhVienNhieuRangBuoc(ObjectContainer db){
        Query query = db.query();
        query.constrain(SinhVien.class);
        query.sortBy(new QueryComparator<SinhVien>(){
            public int compare(SinhVien sv1, SinhVien sv2){
                //return (int)Math
                  //     .signum(sv1.layTen().length() - sv2.layTen().length());
                //return Integer
                  //     .compare(sv1.layTen().length(), sv2.layTen().length());
                return Integer.compare(sv1.layMSV(), sv2.layMSV());
            }
        });
        Constraint constr = query.descend("_ten")
                .constrain("Quan").endsWith(true);
        query.descend("_msv").orderDescending()
                .constrain(11).greater().or(constr);
        ObjectSet result = query.execute();
        listResult(result);
    }
    //Update Data
    public static void updateSinhVien(ObjectContainer db) {
        ObjectSet result = db
                .queryByExample(new SinhVien("Bui Van Quan", 0));
        SinhVien found = (SinhVien) result.next();
        found.themMSV(11);
        db.store(found);
        System.out.println("Sinh vien sua ma " + found);
        queryDanhSachSinhVien(db);
    }
    
    public static void deleteSinhVienTheoTen(ObjectContainer db) {
        ObjectSet result = db
                .queryByExample(new SinhVien("Bui Van Quan", 0));
        SinhVien found = (SinhVien) result.next();
        db.delete(found); 
        System.out.println("Da xoa " + found);
        queryDanhSachSinhVien(db);
    }
}
