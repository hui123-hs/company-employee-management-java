package com.company.manage.config;

import com.company.manage.annotation.RequireRole;
import com.company.manage.common.FlashUtil;
import com.company.manage.common.WebConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(WebConstants.SESSION_UID) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRole required = AnnotatedElementUtils.findMergedAnnotation(
                    handlerMethod.getMethod(), RequireRole.class);
            if (required == null) {
                required = AnnotatedElementUtils.findMergedAnnotation(
                        handlerMethod.getBeanType(), RequireRole.class);
            }
            if (required != null) {
                String role = String.valueOf(session.getAttribute(WebConstants.SESSION_ROLE));
                boolean allowed = Arrays.asList(required.value()).contains(role);
                if (!allowed) {
                    FlashUtil.error(session, "当前账号没有执行该操作的权限。");
                    response.sendRedirect(request.getContextPath() + "/");
                    return false;
                }
            }
        }
        return true;
    }
}
