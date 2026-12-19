package com.company.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.manage.entity.Employee;
import com.company.manage.vo.EmployeeView;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EmployeeMapper extends BaseMapper<Employee> {

    @Select("""
            <script>
            SELECT eno, ename, gender, birth_date, age, idcard, phone, email,
                   dno, dname, posno, posname, poslevel, hire_date, work_years, status, leave_date
            FROM v_emp_detail
            <where>
              <if test="q != null and q != ''">
                AND (eno LIKE CONCAT('%', #{q}, '%')
                  OR ename LIKE CONCAT('%', #{q}, '%')
                  OR phone LIKE CONCAT('%', #{q}, '%'))
              </if>
              <if test="dno != null and dno != ''"> AND dno = #{dno}</if>
              <if test="status != null and status != ''"> AND status = #{status}</if>
            </where>
            ORDER BY eno
            </script>
            """)
    List<EmployeeView> selectEmployeeViews(@Param("q") String q,
                                           @Param("dno") String dno,
                                           @Param("status") String status);

    @Select("SELECT COALESCE(MAX(eno), '') FROM employee")
    String selectMaxEno();

    @Select("SELECT eno, ename FROM employee ORDER BY eno")
    List<Employee> selectOptions();

    @Select("""
            SELECT eno, ename, gender, birth_date, age, idcard, phone, email,
                   dno, dname, posno, posname, poslevel, hire_date, work_years, status, leave_date
            FROM v_emp_detail
            ORDER BY hire_date DESC, eno DESC
            LIMIT 6
            """)
    List<EmployeeView> selectRecent();
}
