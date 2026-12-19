package com.company.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.manage.entity.Department;
import com.company.manage.vo.DepartmentRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DepartmentMapper extends BaseMapper<Department> {

    @Select("""
            SELECT d.dno, d.dname, d.parent_dno, d.dphone,
                   p.dname AS parent_name,
                   COALESCE(h.headcount, 0) AS headcount
            FROM department d
            LEFT JOIN department p ON d.parent_dno = p.dno
            LEFT JOIN v_dept_headcount h ON d.dno = h.dno
            ORDER BY d.dno
            """)
    List<DepartmentRow> selectDepartmentRows();

    @Select("SELECT COALESCE(MAX(dno), '') FROM department")
    String selectMaxDno();

    @Select("SELECT dno, dname, parent_dno, dphone, create_time FROM department ORDER BY dno")
    List<Department> selectAllOrdered();

    @Select("SELECT COUNT(*) FROM department WHERE parent_dno = #{dno}")
    Long countChildren(@Param("dno") String dno);
}
