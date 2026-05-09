package com.example.demo.demos.web;

import com.example.demo.demos.web.entity.SysUser;
import com.example.demo.demos.web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    private UserService userService;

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

    /**
     * POST 修改密码: Body { "username": "admin", "oldPassword": "123456", "newPassword": "abcdef" }
     */
    @PostMapping("/change-password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> body) {
        try {
            userService.changePassword(body.get("username"), body.get("oldPassword"), body.get("newPassword"));
            return result(true, "密码修改成功");
        } catch (IllegalArgumentException e) {
            return result(false, e.getMessage());
        }
    }

    private Map<String, Object> doLogin(String username, String password) {
        try {
            SysUser user = userService.login(username, password);
            return result(true, "登录成功 " + user.getUsername());
        } catch (IllegalArgumentException e) {
            return result(false, e.getMessage());
        }
    }

    private Map<String, Object> result(boolean success, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("message", message);
        return map;
    }
}
