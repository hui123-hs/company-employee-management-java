package com.company.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;

@TableName("employment_history")
public class EmploymentHistory {

    @TableId(value = "hno", type = IdType.AUTO)
    private Integer hno;
    private String eno;
    private String dno;
    private String posno;
    @TableField("change_type")
    private String changeType;
    @TableField("start_date")
    private LocalDate startDate;
    @TableField("end_date")
    private LocalDate endDate;
    private String remark;

    public Integer getHno() { return hno; }
    public void setHno(Integer hno) { this.hno = hno; }
    public String getEno() { return eno; }
    public void setEno(String eno) { this.eno = eno; }
    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getPosno() { return posno; }
    public void setPosno(String posno) { this.posno = posno; }
    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
