package com.company.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.manage.common.BusinessException;
import com.company.manage.common.CodeUtil;
import com.company.manage.common.DateUtil;
import com.company.manage.common.DbErrorUtil;
import com.company.manage.common.TextUtil;
import com.company.manage.entity.Employee;
import com.company.manage.form.EmployeeForm;
import com.company.manage.mapper.EmployeeMapper;
import com.company.manage.vo.EmployeeView;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public List<EmployeeView> list(String q, String dno, String status) {
        return employeeMapper.selectEmployeeViews(
                TextUtil.nullIfBlank(q),
                TextUtil.nullIfBlank(dno),
                TextUtil.nullIfBlank(status));
    }

    public List<Employee> listOptions() {
        return employeeMapper.selectOptions();
    }

    public String nextEno() {
        return CodeUtil.nextCode("E", employeeMapper.selectMaxEno(), 4);
    }

    public Employee find(String eno) {
        return employeeMapper.selectById(eno);
    }

    public void add(EmployeeForm form) {
        Employee employee = build(form, null);
        if (employeeMapper.selectById(employee.getEno()) != null) {
            throw new BusinessException("工号 " + employee.getEno() + " 已存在，请更换工号后重新提交。");
        }
        if (idcardExists(employee.getIdcard(), null)) {
            throw new BusinessException("该身份证号已登记过员工，请核对后重试。");
        }
        try {
            employeeMapper.insert(employee);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(DbErrorUtil.friendlyMessage(e));
        }
    }

    public void update(String eno, EmployeeForm form) {
        if (employeeMapper.selectById(eno) == null) {
            throw new BusinessException("要修改的员工不存在。");
        }
        Employee employee = build(form, eno);
        if (idcardExists(employee.getIdcard(), eno)) {
            throw new BusinessException("该身份证号已被其他员工使用，请核对后重试。");
        }
        try {
            employeeMapper.updateById(employee);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(DbErrorUtil.friendlyMessage(e));
        }
    }

    private Employee build(EmployeeForm form, String fixedEno) {
        String eno = fixedEno != null ? fixedEno : TextUtil.upper(form.getEno());
        String ename = TextUtil.trim(form.getEname());
        String gender = TextUtil.trim(form.getGender());
        String birthDateText = TextUtil.trim(form.getBirthDate());
        String idcard = TextUtil.upper(form.getIdcard());
        String dno = TextUtil.trim(form.getDno());
        String posno = TextUtil.trim(form.getPosno());
        String hireDateText = TextUtil.trim(form.getHireDate());
        String status = TextUtil.trim(form.getStatus());
        String leaveDateText = TextUtil.trim(form.getLeaveDate());

        require(eno, "员工工号");
        require(ename, "姓名");
        require(gender, "性别");
        require(birthDateText, "出生日期");
        require(idcard, "身份证号");
        require(dno, "部门");
        require(posno, "岗位");
        require(hireDateText, "入职日期");
        require(status, "状态");

        LocalDate birthDate = DateUtil.parse(birthDateText, "出生日期");
        LocalDate hireDate = DateUtil.parse(hireDateText, "入职日期");
        LocalDate leaveDate = DateUtil.parse(leaveDateText, "离职日期");
        if (leaveDate != null && leaveDate.isBefore(hireDate)) {
            throw new BusinessException("离职日期不能早于入职日期，请检查后重新提交。");
        }

        Employee employee = new Employee();
        employee.setEno(eno);
        employee.setEname(ename);
        employee.setGender(gender);
        employee.setBirthDate(birthDate);
        employee.setIdcard(idcard);
        employee.setPhone(TextUtil.nullIfBlank(form.getPhone()));
        employee.setEmail(TextUtil.nullIfBlank(form.getEmail()));
        employee.setDno(dno);
        employee.setPosno(posno);
        employee.setHireDate(hireDate);
        employee.setStatus(status);
        employee.setLeaveDate(leaveDate);
        return employee;
    }

    private void require(String value, String label) {
        if (value == null || value.isEmpty()) {
            throw new BusinessException(label + "不能为空，请完整填写带 * 的必填项。");
        }
    }

    private boolean idcardExists(String idcard, String excludeEno) {
        LambdaQueryWrapper<Employee> query = new LambdaQueryWrapper<Employee>()
                .eq(Employee::getIdcard, idcard);
        if (excludeEno != null) {
            query.ne(Employee::getEno, excludeEno);
        }
        return employeeMapper.selectCount(query) > 0;
    }
}
