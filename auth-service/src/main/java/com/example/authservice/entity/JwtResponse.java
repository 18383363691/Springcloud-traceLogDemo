package com.example.authservice.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @ClassName：JwtResponse
 * @Author: xuli
 * @Date: 2025/8/26 22:56
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Data
@JsonInclude
public class JwtResponse {
    private String token;
    private boolean isExpiration;
    private String error;

    // 必须有无参构造函数
    public JwtResponse() {}

    public JwtResponse(String token,String error) {
        this.token = token;
        this.error=error;
    }

    public JwtResponse(String token, boolean isExpiration, String error) {
        this.token = token;
        this.isExpiration = isExpiration;
        this.error = error;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isExpiration() {
        return isExpiration;
    }

    public void setExpiration(boolean expiration) {
        isExpiration = expiration;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}