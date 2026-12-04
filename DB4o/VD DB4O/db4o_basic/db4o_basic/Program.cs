using Db4objects.Db4o;
using Db4objects.Db4o.Query;
using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using Db4objects.Db4o.Linq;

namespace db4o_basic
{
    class Program
    {
        static string DB_FILE = "db4o_net.db4o";
        static void Main(string[] args)
        {
            //open database file "db4o_net.data"
            using (IObjectContainer db = Db4oFactory.OpenFile(DB_FILE))
            {
                //StoreObject(db);
                QueryDanhSachSinhVien(db);
                //QBESinhVienTheoTen(db);
                //NQSinhVienTheoMaSV(db);
                //NQSinhVienNhieuDieuKien(db);
                //NQSinhVienDieuKienTuyY(db);
                //SODASinhVienTheoTen(db);
                //SODASinhVienBoQuaMaSV(db);
                //SODASinhVienNhieuRangBuoc(db);
                LINQSinhVienTheoTen(db);
                LINQSinhVienNhieuDieuKien(db);
                //UpdateSinhVien(db);
                //DeleteSinhVienTheoMSV(db);

                db.Close(); //Close database
                //File.Delete(DB_FILE); //Delete file database
                Console.ReadKey();
            }
        }
        
        public static void StoreObject(IObjectContainer db)
        {
            //Create object
            GiaoVien gv1 = new GiaoVien("Hoang Thanh Tung", 4000);
            GiaoVien gv2 = new GiaoVien("Nguyen Thi Ngoc", 5200);
            GiaoVien gv3 = new GiaoVien("Dang Huu Thinh", 4000);
            GiaoVien gv4 = new GiaoVien("Tran Phuong Dung", 5200);

            //Store object in the database
            db.Store(gv1);
            db.Store(gv2);
            db.Store(gv3);
            db.Store(gv4);

            SinhVien sv1 = new SinhVien("Bui Thi Lan Anh", 11);
            SinhVien sv2 = new SinhVien("Bui Van Quan", 2);
            SinhVien sv3 = new SinhVien("Bui Van Quang", 31);
            SinhVien sv4 = new SinhVien("Bui Van Quan", 14);
            db.Store(sv1);
            db.Store(sv2);
            db.Store(sv3);
            db.Store(sv4);

            KhoaHoc kh101 = new KhoaHoc("OODB", gv1);
            KhoaHoc kh102 = new KhoaHoc("Mang co ban", gv2);
            kh101.themSinhVien(sv2);
            kh102.themSinhVien(sv1);
            kh102.themSinhVien(sv2);
            db.Store(kh101);
            db.Store(kh102);
        }
        public static void ListResult(IObjectSet result)
        {
            Console.WriteLine(result.Count);
            foreach (object item in result)
            {
                Console.WriteLine(item);
            }
        }

        //QBE
        public static void QBESinhVienTheoTen(IObjectContainer db)
        {
            SinhVien proto = new SinhVien("Bui Van Quan", 0);
            IObjectSet result = db.QueryByExample(proto);
            ListResult(result);
        }
        public static void QueryDanhSachSinhVien(IObjectContainer db)
        {
            IObjectSet result = db.QueryByExample(typeof(SinhVien));
            ListResult(result);
        }

        //Native Queries
        public static void NQSinhVienTheoMaSV(IObjectContainer db)
        {
            IList <SinhVien> sv_n = db.Query <SinhVien> (delegate (SinhVien sv) {
                return sv.layMSV() == 31;
            }); 
            Console.WriteLine(sv_n.Count);
            foreach (object item in sv_n)
            {
                Console.WriteLine(item);
            }
        }
        public static void NQSinhVienNhieuDieuKien(IObjectContainer db)
        {
            IList<SinhVien> sv_n = db.Query<SinhVien>(delegate (SinhVien sv) {
                return sv.layMSV() > 0
                    && sv.layMSV() < 10
                    || sv._ten == "Bui Van Quan";
            });
            Console.WriteLine(sv_n.Count);
            foreach (object item in sv_n)
            {
                Console.WriteLine(item);
            }
        }
        public class NQTuyYSinhVien : Predicate
        {
            private int[] ds_thi;
            public NQTuyYSinhVien(int[] ds)
            {
                ds_thi = ds;
            }
            public bool Match(SinhVien sv)
            {
                foreach (int ds in ds_thi)
                {
                    if(sv.layMSV() == ds)
                    {
                        return true;
                    }
                }
                return sv._ten.EndsWith("Quan");
            }
        }
        public static void NQSinhVienDieuKienTuyY(IObjectContainer db)
        {
            IObjectSet result = db.Query(new NQTuyYSinhVien(new int[] { 1, 10 }));
            ListResult(result);
        }

        //SODA Query
        public static void SODASinhVienTheoTen(IObjectContainer db)
        {
            IQuery query = db.Query();
            query.Constrain(typeof(SinhVien));
            query.Descend("_ten").Constrain("Bui Van Quan");
            IObjectSet result = query.Execute();
            ListResult(result);
        }
        public static void SODASinhVienBoQuaMaSV(IObjectContainer db)
        {
            IQuery query = db.Query();
            query.Constrain(typeof(SinhVien));
            query.Descend("_msv").Constrain(2).Not();
            IObjectSet result = query.Execute();
            ListResult(result);
        }
   
        public static void SODASinhVienNhieuRangBuoc(IObjectContainer db)
        {
            IQuery query = db.Query();
            query.Constrain(typeof(SinhVien));
            IConstraint constr = query.Descend("_ten")
                .Constrain("Bui").StartsWith(true);
            query.Descend("_msv").OrderDescending()
                .Constrain(0).Greater().Or(constr);
            IObjectSet result = query.Execute();
            ListResult(result);
        }

        //LINQ Query
        public static void LINQSinhVienTheoTen(IObjectContainer db)
        {
            IEnumerable<SinhVien> result = from SinhVien sv in db
                                           where sv._ten.EndsWith("Quan")
                                           select sv;
            Console.WriteLine(result.Count());
            foreach (object item in result)
            {
                Console.WriteLine(item);
            }
        }
        public static void LINQSinhVienNhieuDieuKien(IObjectContainer db)
        {
            IEnumerable<SinhVien> result = from SinhVien sv in db
                                           where sv._ten.StartsWith("Bui")
                                           && (sv.layMSV() > 0 && sv.layMSV() < 10)
                                           select sv;
            Console.WriteLine(result.Count());
            foreach (object item in result)
            {
                Console.WriteLine(item);
            }
        }
        public static void UpdateSinhVien(IObjectContainer db)
        {
            IObjectSet result = db.QueryByExample(new SinhVien("Bui Van Quan",0));
            SinhVien  found = (SinhVien )result.Next();
            found.themMSV(11);
            db.Store(found);
            Console.WriteLine("Sua ma sinh vien cho " + found);
            QueryDanhSachSinhVien(db);
        }
        public static void DeleteSinhVienTheoMSV(IObjectContainer db)
        {
            IObjectSet result = db.QueryByExample(new SinhVien(null, 1));
            SinhVien found = (SinhVien)result.Next();
            Console.WriteLine("Da xoa " + found);
            db.Delete(found);
            QueryDanhSachSinhVien(db);
        }
    }
}