package com.example.authservice.service;

import com.example.authservice.entity.JwtResponse;

public interface AuthService {

    /**
     * 校验token
     * @param token
     * @param loginName
     * @return
     */
    JwtResponse validToken(String token, String loginName);

    /**
     * 刷新token
     * @param token
     * @param loginName
     * @return
     */
    boolean refreshToken(String token,String loginName);
}
