package com.company.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.manage.common.BusinessException;
import com.company.manage.common.CodeUtil;
import com.company.manage.common.DbErrorUtil;
import com.company.manage.common.TextUtil;
import com.company.manage.entity.Department;
import com.company.manage.form.DepartmentForm;
import com.company.manage.mapper.DepartmentMapper;
import com.company.manage.vo.DepartmentRow;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentService {

    private final DepartmentMapper departmentMapper;

    public DepartmentService(DepartmentMapper departmentMapper) {
        this.departmentMapper = departmentMapper;
    }

    public List<DepartmentRow> listRows() {
        List<DepartmentRow> rows = departmentMapper.selectDepartmentRows();
        Map<String, DepartmentRow> byNo = new HashMap<>();
        for (DepartmentRow row : rows) {
            byNo.put(row.getDno(), row);
        }
        for (DepartmentRow row : rows) {
            int depth = 0;
            String parent = row.getParentDno();
            while (parent != null && byNo.containsKey(parent) && depth < 20) {
                depth++;
                parent = byNo.get(parent).getParentDno();
            }
            row.setPrefix("　".repeat(depth) + (depth > 0 ? "├─ " : ""));
            if (row.getHeadcount() == null) {
                row.setHeadcount(0L);
            }
        }
        return rows;
    }

    public List<Department> listOptions() {
        return departmentMapper.selectAllOrdered();
    }

    public String nextDno() {
        return CodeUtil.nextCode("D", departmentMapper.selectMaxDno(), 3);
    }

    public Department find(String dno) {
        return departmentMapper.selectById(dno);
    }

    public long countAll() {
        Long count = departmentMapper.selectCount(null);
        return count == null ? 0 : count;
    }

    public void add(DepartmentForm form) {
        String dno = TextUtil.upper(form.getDno());
        String dname = TextUtil.trim(form.getDname());
        if (dno.isEmpty() || dname.isEmpty()) {
            throw new BusinessException("部门编号和部门名称不能为空。");
        }
        if (departmentMapper.selectById(dno) != null) {
            throw new BusinessException("部门编号 " + dno + " 已存在，请更换后重试。");
        }
        String parentDno = TextUtil.nullIfBlank(form.getParentDno());
        validateParent(parentDno, null);
        Department department = new Department();
        department.setDno(dno);
        department.setDname(dname);
        department.setParentDno(parentDno);
        department.setDphone(TextUtil.nullIfBlank(form.getDphone()));
        try {
            departmentMapper.insert(department);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(DbErrorUtil.friendlyMessage(e));
        }
    }

    public void update(String dno, DepartmentForm form) {
        String dname = TextUtil.trim(form.getDname());
        if (dname.isEmpty()) {
            throw new BusinessException("部门名称不能为空。");
        }
        String parentDno = TextUtil.nullIfBlank(form.getParentDno());
        if (dno.equals(parentDno)) {
            throw new BusinessException("上级部门不能选择当前部门本身。");
        }
        validateParent(parentDno, dno);
        Department department = new Department();
        department.setDno(dno);
        department.setDname(dname);
        department.setParentDno(parentDno);
        department.setDphone(TextUtil.nullIfBlank(form.getDphone()));
        try {
            departmentMapper.updateById(department);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(DbErrorUtil.friendlyMessage(e));
        }
    }

    public void delete(String dno) {
        try {
            int deleted = departmentMapper.deleteById(dno);
            if (deleted == 0) {
                throw new BusinessException("部门不存在或已被删除。");
            }
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("删除失败：该部门下仍有员工或下级部门引用，无法删除（外键约束 1451）。请先调整人员或子部门后再试。");
        }
    }

    private void validateParent(String parentDno, String selfDno) {
        if (parentDno == null) {
            return;
        }
        if (parentDno.equals(selfDno)) {
            throw new BusinessException("上级部门不能选择当前部门本身。");
        }
        if (departmentMapper.selectById(parentDno) == null) {
            throw new BusinessException("上级部门不存在，请重新选择。");
        }
    }

    public long countTopLevel() {
        return departmentMapper.selectAllOrdered().stream().filter(d -> d.getParentDno() == null).count();
    }

    public boolean nameExists(String dname, String excludeDno) {
        LambdaQueryWrapper<Department> query = new LambdaQueryWrapper<Department>()
                .eq(Department::getDname, dname);
        if (excludeDno != null) {
            query.ne(Department::getDno, excludeDno);
        }
        return departmentMapper.selectCount(query) > 0;
    }
}
