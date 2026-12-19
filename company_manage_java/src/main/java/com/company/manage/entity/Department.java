package com.company.manage.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("department")
public class Department {

    @TableId(value = "dno", type = IdType.INPUT)
    private String dno;
    private String dname;
    @TableField(value = "parent_dno", updateStrategy = FieldStrategy.ALWAYS)
    private String parentDno;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String dphone;
    @TableField("create_time")
    private LocalDateTime createTime;

    public String getDno() { return dno; }
    public void setDno(String dno) { this.dno = dno; }
    public String getDname() { return dname; }
    public void setDname(String dname) { this.dname = dname; }
    public String getParentDno() { return parentDno; }
    public void setParentDno(String parentDno) { this.parentDno = parentDno; }
    public String getDphone() { return dphone; }
    public void setDphone(String dphone) { this.dphone = dphone; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
