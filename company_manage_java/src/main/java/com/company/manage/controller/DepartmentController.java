package com.company.manage.controller;

import com.company.manage.annotation.RequireRole;
import com.company.manage.common.BusinessException;
import com.company.manage.common.FlashUtil;
import com.company.manage.common.WebConstants;
import com.company.manage.entity.Department;
import com.company.manage.form.DepartmentForm;
import com.company.manage.service.DepartmentService;
import com.company.manage.vo.DepartmentRow;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(Model model) {
        List<DepartmentRow> depts = departmentService.listRows();
        model.addAttribute("depts", depts);
        model.addAttribute("total", depts.size());
        model.addAttribute("topCount", departmentService.countTopLevel());
        populatePage(model, "组织管理 / 部门管理");
        return "dept_list";
    }

    @GetMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String addPage(Model model) {
        DepartmentForm form = new DepartmentForm();
        form.setDno(departmentService.nextDno());
        populateForm(model, form, null, "新增部门");
        return "dept_form";
    }

    @PostMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String add(@ModelAttribute("form") DepartmentForm form,
                      HttpSession session, Model model) {
        try {
            departmentService.add(form);
        } catch (BusinessException e) {
            populateForm(model, form, null, "新增部门");
            model.addAttribute("error", e.getMessage());
            return "dept_form";
        }
        FlashUtil.success(session, "部门 " + form.getDname() + " 添加成功。");
        return "redirect:/departments";
    }

    @GetMapping("/edit/{dno}")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String editPage(@PathVariable String dno, Model model, HttpSession session) {
        Department department = departmentService.find(dno);
        if (department == null) {
            FlashUtil.error(session, "要修改的部门不存在。");
            return "redirect:/departments";
        }
        DepartmentForm form = new DepartmentForm();
        form.setDno(department.getDno());
        form.setDname(department.getDname());
        form.setParentDno(department.getParentDno());
        form.setDphone(department.getDphone());
        populateForm(model, form, department, "修改部门");
        return "dept_form";
    }

    @PostMapping("/edit/{dno}")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String edit(@PathVariable String dno, @ModelAttribute("form") DepartmentForm form,
                       HttpSession session, Model model) {
        Department department = departmentService.find(dno);
        if (department == null) {
            FlashUtil.error(session, "要修改的部门不存在。");
            return "redirect:/departments";
        }
        try {
            departmentService.update(dno, form);
        } catch (BusinessException e) {
            populateForm(model, form, department, "修改部门");
            model.addAttribute("error", e.getMessage());
            return "dept_form";
        }
        FlashUtil.success(session, "部门 " + form.getDname() + " 修改成功。");
        return "redirect:/departments";
    }

    @PostMapping("/delete/{dno}")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String delete(@PathVariable String dno, HttpSession session) {
        try {
            departmentService.delete(dno);
            FlashUtil.success(session, "部门 " + dno + " 已删除。");
        } catch (BusinessException e) {
            FlashUtil.error(session, e.getMessage());
        }
        return "redirect:/departments";
    }

    private void populatePage(Model model, String crumb) {
        model.addAttribute("active", "departments");
        model.addAttribute("pageTitle", "部门管理");
        model.addAttribute("pageCrumb", crumb);
    }

    private void populateForm(Model model, DepartmentForm form, Department department, String mode) {
        model.addAttribute("form", form);
        model.addAttribute("dept", department);
        model.addAttribute("parents", departmentService.listOptions());
        model.addAttribute("formAction", department == null ? "/departments/add" : "/departments/edit/" + department.getDno());
        populatePage(model, "组织管理 / 部门管理 / " + mode);
    }
}
