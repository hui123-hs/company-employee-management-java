package com.company.manage.controller;

import com.company.manage.annotation.RequireRole;
import com.company.manage.common.WebConstants;
import com.company.manage.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    @RequireRole(WebConstants.ROLE_ADMIN)
    public String users(Model model) {
        model.addAttribute("users", userService.listUsers());
        model.addAttribute("active", "users");
        model.addAttribute("pageTitle", "账号管理");
        model.addAttribute("pageCrumb", "系统管理 / 账号管理");
        return "users";
    }
}
