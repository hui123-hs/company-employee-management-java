package com.company.manage.vo;

import java.time.LocalDate;

public class EmployeeView {

    private String eno;
    private String ename;
    private String gender;
    private LocalDate birthDate;
    private Integer age;
    private String idcard;
    private String phone;
    private String email;
    private String dno;
    private String dname;
    private String posno;
    private String posname;
    private Integer poslevel;
    private LocalDate hireDate;
    private Integer workYears;
    private String status;
    private LocalDate leaveDate;

    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getIdcard() { return idcard; }
    public void setIdcard(String idcard) { this.idcard = idcard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getDname() { return dname; }
    public void setDname(String dname) { this.dname = dname; }
    public String getPosno() { return posno; }
    public void setPosno(String posno) { this.posno = posno; }
    public String getPosname() { return posname; }
    public void setPosname(String posname) { this.posname = posname; }
    public Integer getPoslevel() { return poslevel; }
    public void setPoslevel(Integer poslevel) { this.poslevel = poslevel; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public Integer getWorkYears() { return workYears; }
    public void setWorkYears(Integer workYears) { this.workYears = workYears; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getLeaveDate() { return leaveDate; }
    public void setLeaveDate(LocalDate leaveDate) { this.leaveDate = leaveDate; }
}
