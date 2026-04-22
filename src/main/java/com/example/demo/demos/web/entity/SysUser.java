package com.example.demo.demos.web.entity;

public class SysUser {

    private Long id;
    private String username;
    /** MD5 加密后的密码 */
    private String password;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
