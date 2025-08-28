package com.example.authservice.user.entity;

import lombok.Data;

/**
 * @ClassName：UserDto
 * @Author: xuli
 * @Date: 2025/8/26 22:10
 * @Description: 必须描述类做什么事情, 实现什么功能
 */

public class UserDto {
    private Integer id;
    private String loginName;
    private String password;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
