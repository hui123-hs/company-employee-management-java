package com.company.manage.controller;

import com.company.manage.common.BusinessException;
import com.company.manage.common.FlashUtil;
import com.company.manage.common.WebConstants;
import com.company.manage.form.LoginForm;
import com.company.manage.form.RegisterForm;
import com.company.manage.service.UserService;
import com.company.manage.vo.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(WebConstants.SESSION_UID) != null) {
            return "redirect:/";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new LoginForm());
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("form") LoginForm form, HttpSession session, Model model) {
        CurrentUser user = userService.login(form.getUsername(), form.getPassword());
        if (user == null) {
            model.addAttribute("error", "用户名或密码错误，请检查后重新输入。");
            return "login";
        }
        session.setAttribute(WebConstants.SESSION_UID, user.getUid());
        session.setAttribute(WebConstants.SESSION_USERNAME, user.getUsername());
        session.setAttribute(WebConstants.SESSION_ROLE, user.getRole());
        session.setAttribute(WebConstants.SESSION_ENAME, user.getEname());
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(WebConstants.SESSION_UID) != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterForm form,
                           HttpSession session, Model model) {
        try {
            userService.register(form);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        FlashUtil.success(session, "注册成功，请使用新账号登录。");
        return "redirect:/login";
    }

    @RequestMapping(value = "/logout", method = {RequestMethod.GET, RequestMethod.POST})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
