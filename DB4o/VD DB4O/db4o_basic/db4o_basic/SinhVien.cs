using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace db4o_basic
{
    class SinhVien : Nguoi
    {
        private int _msv;
        public SinhVien(string tensv, int msv):base(tensv)
        {
            this._msv = msv;
        }

        public override string ToString()
        {
            return base.ToString() + " - " + _msv;
        }

        public int layMSV()
        {
            return _msv;
        }

        public void themMSV(int msv)
        {
            this._msv = msv;
        }
    }
}
