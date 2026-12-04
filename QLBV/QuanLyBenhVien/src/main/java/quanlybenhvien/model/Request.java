package quanlybenhvien.model;

import java.io.Serializable;

public class Request implements Serializable {
    private String action; // CREATE_BENHNHAN, GET_ALL_BENHNHAN, FIND_BENHNHAN, ...
    private Object data;

    public Request(String action, Object data) {
        this.action = action;
        this.data = data;
    }

    public String getAction() { return action; }
    public Object getData() { return data; }
}