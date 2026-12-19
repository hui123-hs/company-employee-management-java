package com.company.manage.vo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UserView {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Integer uid;
    private String username;
    private String role;
    private String eno;
    private String ename;
    private LocalDateTime lastLogin;
    private LocalDateTime createTime;

    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public String getLastLoginText() {
        return lastLogin == null ? "从未登录" : FORMATTER.format(lastLogin);
    }

    public String getCreateTimeText() {
        return createTime == null ? "—" : FORMATTER.format(createTime);
    }
}
