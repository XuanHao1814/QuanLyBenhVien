using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace db4o_basic
{
    class KhoaHoc
    {
        private string _ten;
        private ISet<SinhVien> _sinhvien_n = new HashSet<SinhVien>();
        private GiaoVien _giaovien;

        public KhoaHoc(string tenkh, GiaoVien gv)
        {
            this._ten = tenkh;
            this._giaovien = gv;
        }

        public override string ToString()
        {
            return "Khoa hoc: " + _ten + ",Giao vien: " +_giaovien._ten;
        }

        public void themSinhVien(SinhVien sv)
        {
            _sinhvien_n.Add(sv);
        }

        public string layTen()
        {
            return _ten;
        }

        public ISet<SinhVien> laySinhVien()
        {
            return _sinhvien_n;
        }

        public GiaoVien layGiaoVien()
        {
            return _giaovien;
        }
    }
}
