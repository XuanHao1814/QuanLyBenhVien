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
import java.util.ArrayList;


public class KhoaHoc {

	private String _ten;
	
	private ArrayList<SinhVien> _sinhvien_n = new ArrayList<SinhVien>();
	private GiaoVien _giaovien;
	
	public KhoaHoc(GiaoVien giaovien, String ten){
		this._ten = ten;
		this._giaovien = giaovien;
	}
	
	public String toString(){
		return "Khoa hoc: " + _ten + ", Giao vien: " + _giaovien;
	}
	
	public void themSinhVien(SinhVien ..._sinhvien_n){
		for (SinhVien sv: _sinhvien_n){
			this._sinhvien_n.add(sv);
		}
	}
	
	public String layTen(){
		return _ten;
	}
	
	public ArrayList<SinhVien> laySinhVien(){
		return _sinhvien_n;
	}
	
	public GiaoVien layGiaoVien(){
		return _giaovien;
	}
}
