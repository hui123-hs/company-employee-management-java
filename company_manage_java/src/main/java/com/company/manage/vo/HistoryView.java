package com.company.manage.vo;

import java.time.LocalDate;

public class HistoryView {

    private Integer hno;
    private String eno;
    private String ename;
    private String dno;
    private String dname;
    private String posno;
    private String posname;
    private String changeType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String remark;

    public Integer getHno() { return hno; }
    public void setHno(Integer hno) { this.hno = hno; }
    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public String getEname() { return ename; }
    public void setEname(String ename) { this.ename = ename; }
    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getDname() { return dname; }
    public void setDname(String dname) { this.dname = dname; }
    public String getPosno() { return posno; }
    public void setPosno(String posno) { this.posno = posno; }
    public String getPosname() { return posname; }
    public void setPosname(String posname) { this.posname = posname; }
    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
