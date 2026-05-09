package com.example.demo.demos.web.service;

import com.example.demo.demos.web.entity.SysUser;

public interface UserService {

    /**
     * 登录验证，成功返回用户对象，失败抛出 IllegalArgumentException
     */
    SysUser login(String username, String password);

    /**
     * 修改密码，需验证旧密码，失败抛出 IllegalArgumentException
     */
    void changePassword(String username, String oldPassword, String newPassword);
}
