package com.company.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.manage.entity.EmploymentHistory;
import com.company.manage.vo.HistoryView;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EmploymentHistoryMapper extends BaseMapper<EmploymentHistory> {

    @Select("""
            <script>
            SELECT hno, eno, ename, dno, dname, posno, posname,
                   change_type, start_date, end_date, remark
            FROM v_emp_history
            <where>
              <if test="q != null and q != ''">
                AND (eno LIKE CONCAT('%', #{q}, '%')
                  OR ename LIKE CONCAT('%', #{q}, '%'))
              </if>
              <if test="changeType != null and changeType != ''">
                AND change_type = #{changeType}
              </if>
            </where>
            ORDER BY hno
            </script>
            """)
    List<HistoryView> selectHistoryViews(@Param("q") String q,
                                         @Param("changeType") String changeType);
}
