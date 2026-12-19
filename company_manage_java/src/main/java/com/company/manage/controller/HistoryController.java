package com.company.manage.controller;

import com.company.manage.annotation.RequireRole;
import com.company.manage.common.BusinessException;
import com.company.manage.common.FlashUtil;
import com.company.manage.common.WebConstants;
import com.company.manage.form.HistoryForm;
import com.company.manage.service.DepartmentService;
import com.company.manage.service.EmployeeService;
import com.company.manage.service.EmploymentHistoryService;
import com.company.manage.service.PositionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/history")
public class HistoryController {

    private final EmploymentHistoryService historyService;
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final PositionService positionService;

    public HistoryController(EmploymentHistoryService historyService,
                             EmployeeService employeeService,
                             DepartmentService departmentService,
                             PositionService positionService) {
        this.historyService = historyService;
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    @GetMapping
    public String list(@RequestParam(required = false, defaultValue = "") String q,
                       @RequestParam(required = false, defaultValue = "") String changeType,
                       Model model) {
        model.addAttribute("records", historyService.list(q, changeType));
        model.addAttribute("q", q);
        model.addAttribute("changeType", changeType);
        populatePage(model, "组织管理 / 任职变动");
        return "history_list";
    }

    @GetMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String addPage(Model model) {
        HistoryForm form = new HistoryForm();
        form.setChangeType("转正");
        form.setStartDate(LocalDate.now().toString());
        populateForm(model, form, "新增变动记录");
        return "history_form";
    }

    @PostMapping("/add")
    @RequireRole({WebConstants.ROLE_ADMIN, WebConstants.ROLE_HR})
    public String add(@ModelAttribute("form") HistoryForm form, HttpSession session,
                      Model model, RedirectAttributes redirectAttributes) {
        try {
            historyService.add(form);
        } catch (BusinessException e) {
            populateForm(model, form, "新增变动记录");
            model.addAttribute("error", e.getMessage());
            return "history_form";
        }
        FlashUtil.success(session, "任职变动记录添加成功。");
        redirectAttributes.addAttribute("q", form.getEno());
        return "redirect:/history";
    }

    private void populatePage(Model model, String crumb) {
        model.addAttribute("active", "history");
        model.addAttribute("pageTitle", "任职变动");
        model.addAttribute("pageCrumb", crumb);
    }

    private void populateForm(Model model, HistoryForm form, String mode) {
        model.addAttribute("form", form);
        model.addAttribute("employees", employeeService.listOptions());
        model.addAttribute("depts", departmentService.listOptions());
        model.addAttribute("positions", positionService.listAll());
        populatePage(model, "组织管理 / 任职变动 / " + mode);
    }
}
