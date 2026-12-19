package com.company.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.manage.entity.SysUser;
import com.company.manage.vo.UserView;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("""
            SELECT u.uid, u.username, u.pwd_hash, u.role, u.eno,
                   u.last_login, u.create_time, e.ename
            FROM sys_user u
            LEFT JOIN employee e ON u.eno = e.eno
            WHERE u.username = #{username}
            """)
    SysUser selectByUsername(@Param("username") String username);

    @Update("UPDATE sys_user SET last_login = NOW() WHERE uid = #{uid}")
    int updateLastLogin(@Param("uid") Integer uid);

    @Select("""
            SELECT u.uid, u.username, u.role, u.eno, u.last_login, u.create_time, e.ename
            FROM sys_user u
            LEFT JOIN employee e ON u.eno = e.eno
            ORDER BY u.uid
            """)
    List<UserView> selectUserViews();
}
