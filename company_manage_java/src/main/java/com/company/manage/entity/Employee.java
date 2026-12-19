package com.company.manage.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;

@TableName("employee")
public class Employee {

    @TableId(value = "eno", type = IdType.INPUT)
    private String eno;
    private String ename;
    private String gender;
    @TableField("birth_date")
    private LocalDate birthDate;
    private String idcard;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String phone;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String email;
    private String dno;
    private String posno;
    @TableField("hire_date")
    private LocalDate hireDate;
    private String status;
    @TableField(value = "leave_date", updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate leaveDate;

    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getIdcard() { return idcard; }
    public void setIdcard(String idcard) { this.idcard = idcard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getPosno() { return posno; }
    public void setPosno(String posno) { this.posno = posno; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getLeaveDate() { return leaveDate; }
    public void setLeaveDate(LocalDate leaveDate) { this.leaveDate = leaveDate; }
}
