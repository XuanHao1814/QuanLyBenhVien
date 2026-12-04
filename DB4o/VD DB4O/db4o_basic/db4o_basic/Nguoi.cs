using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace db4o_basic
{
    class Nguoi
    {
        public string _ten;
               
        public Nguoi(string ten)
        {
            this._ten = ten;
        }
                
        public override string ToString()
        {
            return "[ " + _ten + " ]";
        }
    }
}
