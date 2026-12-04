using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace db4o_basic
{
    class GiaoVien : Nguoi
    {
        private double _luong;
        public GiaoVien(string tengv, double luong):base(tengv)
        {
            this._luong = luong;
        }

        public double layLuong()
        {
            return _luong;
        }
      
    }
}
