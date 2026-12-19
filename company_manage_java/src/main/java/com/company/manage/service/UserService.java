package com.company.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.manage.common.BusinessException;
import com.company.manage.common.PasswordUtil;
import com.company.manage.common.TextUtil;
import com.company.manage.common.WebConstants;
import com.company.manage.entity.SysUser;
import com.company.manage.form.RegisterForm;
import com.company.manage.mapper.EmployeeMapper;
import com.company.manage.mapper.SysUserMapper;
import com.company.manage.vo.CurrentUser;
import com.company.manage.vo.UserView;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final SysUserMapper userMapper;
    private final EmployeeMapper employeeMapper;

    public UserService(SysUserMapper userMapper, EmployeeMapper employeeMapper) {
        this.userMapper = userMapper;
        this.employeeMapper = employeeMapper;
    }

    public CurrentUser login(String username, String password) {
        String name = TextUtil.trim(username);
        String rawPassword = password == null ? "" : password;
        SysUser user = userMapper.selectByUsername(name);
        if (user == null || !PasswordUtil.hash(rawPassword).equals(user.getPwdHash())) {
            return null;
        }
        userMapper.updateLastLogin(user.getUid());
        String displayName = TextUtil.nullIfBlank(user.getEname());
        if (displayName == null) {
            displayName = user.getUsername();
        }
        return new CurrentUser(user.getUid(), user.getUsername(), user.getRole(), displayName);
    }

    public void register(RegisterForm form) {
        String username = TextUtil.trim(form.getUsername());
        String password = form.getPassword() == null ? "" : form.getPassword();
        String confirm = form.getConfirmPassword() == null ? "" : form.getConfirmPassword();
        String eno = TextUtil.nullIfBlank(form.getEno());

        if (username.length() < 4 || username.length() > 20) {
            throw new BusinessException("用户名长度应为 4～20 个字符。");
        }
        if (password.length() < 6) {
            throw new BusinessException("密码长度不能少于 6 位。");
        }
        if (!password.equals(confirm)) {
            throw new BusinessException("两次输入的密码不一致。");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)) > 0) {
            throw new BusinessException("该用户名已被注册，请更换后重试。");
        }
        if (eno != null && employeeMapper.selectById(eno) == null) {
            throw new BusinessException("填写的员工工号不存在。");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPwdHash(PasswordUtil.hash(password));
        user.setRole(WebConstants.ROLE_STAFF);
        user.setEno(eno);
        try {
            userMapper.insert(user);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("注册失败，请稍后重试或联系管理员。");
        }
    }

    public List<UserView> listUsers() {
        return userMapper.selectUserViews();
    }
}
