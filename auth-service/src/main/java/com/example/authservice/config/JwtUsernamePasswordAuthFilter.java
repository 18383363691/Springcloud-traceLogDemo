package com.example.authservice.config;

import com.example.authservice.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;

/**
 * @ClassName：JwtUsernamePasswordAuthFilter
 * @Author: xuli
 * @Date: 2025/8/27 1:20
 * @Description: 必须描述类做什么事情, 实现什么功能
 */

public class JwtUsernamePasswordAuthFilter extends AbstractAuthenticationProcessingFilter {
    public JwtUsernamePasswordAuthFilter(String defaultFilterProcessesUrl) {
        super(defaultFilterProcessesUrl);
    }


    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response) {
        // 1. 提取用户名密码
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 2. 创建未认证Token
        UsernamePasswordAuthenticationToken authRequest =
                new UsernamePasswordAuthenticationToken(username, password);

        // 3. 委托AuthenticationManager认证
        return getAuthenticationManager().authenticate(authRequest);
    }


    protected void successfulAuthentication(String authResult,HttpServletResponse response) {
        // 4. 生成JWT并写入响应头
        String token = JwtUtil.generateToken(authResult);
        response.addHeader("Authorization", "Bearer " + token);
    }

}

