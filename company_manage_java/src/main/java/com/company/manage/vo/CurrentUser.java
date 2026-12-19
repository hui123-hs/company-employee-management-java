package com.company.manage.vo;

import java.io.Serializable;

public class CurrentUser implements Serializable {

    private Integer uid;
    private String username;
    private String role;
    private String ename;

    public CurrentUser() {
    }

    public CurrentUser(Integer uid, String username, String role, String ename) {
        this.uid = uid;
        this.username = username;
        this.role = role;
        this.ename = ename;
    }

    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
}
