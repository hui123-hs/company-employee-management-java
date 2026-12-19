package com.company.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("sys_user")
public class SysUser {

    @TableId(value = "uid", type = IdType.AUTO)
    private Integer uid;
    private String username;
    @TableField("pwd_hash")
    private String pwdHash;
    private String role;
    private String eno;
    @TableField("last_login")
    private LocalDateTime lastLogin;
    @TableField("create_time")
    private LocalDateTime createTime;
    @TableField(exist = false)
    private String ename;

    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPwdHash() { return pwdHash; }
    public void setPwdHash(String pwdHash) { this.pwdHash = pwdHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
}
