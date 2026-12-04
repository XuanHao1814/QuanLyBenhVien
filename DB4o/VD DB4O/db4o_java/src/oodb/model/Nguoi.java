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
public abstract class Nguoi {
	
    private String _ten;
    
    public Nguoi(String ten) {
        this._ten = ten;
    }

    public String layTen() {
        return _ten;
    }

    public String toString() {
        return "[ " + _ten + " ]";
    }
        
}
