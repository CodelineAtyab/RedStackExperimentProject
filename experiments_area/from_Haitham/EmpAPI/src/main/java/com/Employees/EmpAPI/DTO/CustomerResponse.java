package com.Employees.EmpAPI.DTO;

public class CustomerResponse {
    public String id ;
    public String name ;
    public String msg ;

    public CustomerResponse(String id, String name, String msg) {
        this.id = id;
        this.name = name;
        this.msg = msg;
    }

    public CustomerResponse setId(String id) {
        this.id = id;
        return this;
    }

    public CustomerResponse setName(String name) {
        this.name = name;
        return this;
    }

    public CustomerResponse setMsg(String msg) {
        this.msg = msg;
        return this;
    }
}
