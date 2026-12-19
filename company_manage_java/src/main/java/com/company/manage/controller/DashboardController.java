package com.company.manage.controller;

import com.company.manage.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        var data = dashboardService.load();
        model.addAttribute("data", data);
        model.addAttribute("stats", data.getStats());
        model.addAttribute("deptHeads", data.getDeptHeads());
        model.addAttribute("recent", data.getRecent());
        model.addAttribute("maxHead", data.getMaxHead());
        model.addAttribute("today", data.getToday());
        model.addAttribute("active", "dashboard");
        model.addAttribute("pageTitle", "工作台");
        model.addAttribute("pageCrumb", "首页概览");
        return "dashboard";
    }
}
