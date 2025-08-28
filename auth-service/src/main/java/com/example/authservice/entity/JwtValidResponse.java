package com.example.authservice.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @ClassName：JwtValidResponse
 * @Author: xuli
 * @Date: 2025/8/27 17:57
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@JsonInclude
public class JwtValidResponse {
    private String token;
    private boolean isExpiration;
    private String error;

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
