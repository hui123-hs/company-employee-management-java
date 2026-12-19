package com.company.manage.controller;

import com.company.manage.annotation.RequireRole;
import com.company.manage.common.BusinessException;
import com.company.manage.common.FlashUtil;
import com.company.manage.common.WebConstants;
import com.company.manage.entity.Employee;
import com.company.manage.form.EmployeeForm;
import com.company.manage.service.DepartmentService;
import com.company.manage.service.EmployeeService;
import com.company.manage.service.PositionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final PositionService positionService;

    public EmployeeController(EmployeeService employeeService,
                              DepartmentService departmentService,
                              PositionService positionService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    @GetMapping
    public String list(@RequestParam(required = false, defaultValue = "") String q,
                       @RequestParam(required = false, defaultValue = "") String dno,
                       @RequestParam(required = false, defaultValue = "") String status,
                       Model model) {
        model.addAttribute("employees", employeeService.list(q, dno, status));
        model.addAttribute("depts", departmentService.listOptions());
        model.addAttribute("q", q);
        model.addAttribute("dno", dno);
        model.addAttribute("status", status);
        populatePage(model, "组织管理 / 员工管理");
        return "emp_list";
    }

    @GetMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String addPage(Model model) {
        EmployeeForm form = new EmployeeForm();
        form.setEno(employeeService.nextEno());
        form.setGender("男");
        form.setStatus("在职");
        populateForm(model, form, null, "新增员工");
        return "emp_form";
    }

    @PostMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String add(@ModelAttribute("form") EmployeeForm form,
                      HttpSession session, Model model) {
        try {
            employeeService.add(form);
        } catch (BusinessException e) {
            populateForm(model, form, null, "新增员工");
            model.addAttribute("error", e.getMessage());
            return "emp_form";
        }
        FlashUtil.success(session, "员工 " + form.getEname() + " 添加成功。");
        return "redirect:/employees";
    }

    @GetMapping("/edit/{eno}")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String editPage(@PathVariable String eno, Model model, HttpSession session) {
        Employee employee = employeeService.find(eno);
        if (employee == null) {
            FlashUtil.error(session, "要修改的员工不存在。");
            return "redirect:/employees";
        }
        populateForm(model, toForm(employee), employee, "修改员工");
        return "emp_form";
    }

    @PostMapping("/edit/{eno}")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String edit(@PathVariable String eno, @ModelAttribute("form") EmployeeForm form,
                       HttpSession session, Model model) {
        Employee employee = employeeService.find(eno);
        if (employee == null) {
            FlashUtil.error(session, "要修改的员工不存在。");
            return "redirect:/employees";
        }
        try {
            employeeService.update(eno, form);
        } catch (BusinessException e) {
            populateForm(model, form, employee, "修改员工");
            model.addAttribute("error", e.getMessage());
            return "emp_form";
        }
        FlashUtil.success(session, "员工 " + form.getEname() + " 的信息修改成功。");
        return "redirect:/employees";
    }

    private void populatePage(Model model, String crumb) {
        model.addAttribute("active", "employees");
        model.addAttribute("pageTitle", "员工管理");
        model.addAttribute("pageCrumb", crumb);
    }

    private void populateForm(Model model, EmployeeForm form, Employee employee, String mode) {
        model.addAttribute("form", form);
        model.addAttribute("emp", employee);
        model.addAttribute("depts", departmentService.listOptions());
        model.addAttribute("positions", positionService.listAll());
        model.addAttribute("formAction", employee == null ? "/employees/add" : "/employees/edit/" + employee.getEno());
        populatePage(model, "组织管理 / 员工管理 / " + mode);
    }

    private EmployeeForm toForm(Employee employee) {
        EmployeeForm form = new EmployeeForm();
        form.setEno(employee.getEno());
        form.setEname(employee.getEname());
        form.setGender(employee.getGender());
        form.setBirthDate(employee.getBirthDate() == null ? null : employee.getBirthDate().toString());
        form.setIdcard(employee.getIdcard());
        form.setPhone(employee.getPhone());
        form.setEmail(employee.getEmail());
        form.setDno(employee.getDno());
        form.setPosno(employee.getPosno());
        form.setHireDate(employee.getHireDate() == null ? null : employee.getHireDate().toString());
        form.setStatus(employee.getStatus());
        form.setLeaveDate(employee.getLeaveDate() == null ? null : employee.getLeaveDate().toString());
        return form;
    }
}
