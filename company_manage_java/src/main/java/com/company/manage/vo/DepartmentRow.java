package com.company.manage.vo;

public class DepartmentRow {

    private String dno;
    private String dname;
    private String parentDno;
    private String dphone;
    private String parentName;
    private Long headcount;
    private String prefix;

    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getDname() { return dname; }
    public void setDname(String dname) { this.dname = dname; }
    public String getParentDno() { return parentDno; }
    public void setParentDno(String parentDno) { this.parentDno = parentDno; }
    public String getDphone() { return dphone; }
    public void setDphone(String dphone) { this.dphone = dphone; }
    public String getParentName() { return parentName; }
    public void setParentName(String parentName) { this.parentName = parentName; }
    public Long getHeadcount() { return headcount; }
    public void setHeadcount(Long headcount) { this.headcount = headcount; }
    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
}
