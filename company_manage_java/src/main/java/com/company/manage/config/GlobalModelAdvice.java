package com.company.manage.config;

import com.company.manage.common.FlashUtil;
import com.company.manage.common.RoleUtil;
import com.company.manage.common.WebConstants;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute
    public void addCommonAttributes(Model model, HttpSession session) {
        Object uid = session.getAttribute(WebConstants.SESSION_UID);
        String role = (String) session.getAttribute(WebConstants.SESSION_ROLE);
        boolean loggedIn = uid != null;
        boolean isAdmin = WebConstants.ROLE_ADMIN.equals(role);
        boolean canManage = isAdmin || WebConstants.ROLE_HR.equals(role);

        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("canManage", canManage);
        model.addAttribute("roleLabel", RoleUtil.labels());
        model.addAttribute("statuses", List.of("在职", "试用", "离职"));
        model.addAttribute("genders", List.of("男", "女"));
        model.addAttribute("changeTypes", List.of("入职", "转正", "调岗", "晋升", "离职"));
        model.addAttribute("flashMessages", FlashUtil.popAll(session));
    }
}
