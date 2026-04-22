package com.example.demo.demos.web;

import com.example.demo.demos.web.entity.SysUser;
import com.example.demo.demos.web.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * GET 登录: /auth/login?username=admin&password=123456
     */
    @GetMapping("/login")
    public Map<String, Object> loginGet(@RequestParam String username, @RequestParam String password) {
        return doLogin(username, password);
    }

    /**
     * POST 登录: Body { "username": "admin", "password": "123456" }
     */
    @PostMapping("/login")
    public Map<String, Object> loginPost(@RequestBody Map<String, String> body) {
        return doLogin(body.get("username"), body.get("password"));
    }

    private Map<String, Object> doLogin(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return result(false, "用户名和密码不能为空");
        }

        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            return result(false, "用户名或密码错误");
        }

        if (!md5(password).equals(user.getPassword())) {
            return result(false, "用户名或密码错误");
        }

        return result(true, "登录成功" + username);
    }

    private Map<String, Object> result(boolean success, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("message", message);
        return map;
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
            throw new RuntimeException("MD5 加密失败", e);
        }
    }
}
