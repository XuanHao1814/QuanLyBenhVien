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
public class GiaoVien extends Nguoi {

	private double _luong;
	
	public GiaoVien(String tengv, double luong){
		super(tengv);
       		this._luong = luong;
	}
	
	public double layLuong(){
		return _luong;
	}
}
