/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package oodb.model;

/**
 *
 * @author turni
 */
public class SinhVien extends Nguoi {
	
	private int _msv;
	
	public SinhVien(String tensv, int msv){
		super(tensv);
		this._msv = msv; 
	}
	
	public String toString(){
		return super.toString() + " - " + _msv;
	}
	
	public int layMSV(){
		return _msv;
	}
        
        public void themMSV(int msv){
            this._msv = msv;
        }

}
