package com.company.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

@TableName("`position`")
public class Position {

    @TableId(value = "posno", type = IdType.INPUT)
    private String posno;
    private String posname;
    private Integer poslevel;
    private BigDecimal posbase;

    public String getPosno() { return posno; }
    public void setPosno(String posno) { this.posno = posno; }
    public String getPosname() { return posname; }
    public void setPosname(String posname) { this.posname = posname; }
    public Integer getPoslevel() { return poslevel; }
    public void setPoslevel(Integer poslevel) { this.poslevel = poslevel; }
    public BigDecimal getPosbase() { return posbase; }
    public void setPosbase(BigDecimal posbase) { this.posbase = posbase; }
}
