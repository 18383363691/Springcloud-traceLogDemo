package com.example.gateway.config;

import lombok.Data;

import java.util.List;

/**
 * @ClassName：AuthResponse
 * @Author: xuli
 * @Date: 2025/8/28 0:02
 * @Description: 授权返回信息
 */
@Data
public class AuthResponse {
    private boolean valid;
    private String userId;
    private List<String> roles;
    // 其他用户信息字段
}