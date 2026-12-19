package com.company.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.manage.entity.Position;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PositionMapper extends BaseMapper<Position> {

    @Select("SELECT posno, posname, poslevel, posbase FROM `position` ORDER BY posno")
    List<Position> selectAllOrdered();
}
