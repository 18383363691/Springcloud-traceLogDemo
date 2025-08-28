package com.example.authservice.config;

import com.example.authservice.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * @ClassName：JwtAuthenticationFilter
 * @Author: xuli
 * @Date: 2025/8/27 1:05
 * @Description: 必须描述类做什么事情, 实现什么功能
 */

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String token = resolveToken(request);
        if (token.isBlank() && validateToken(token)) {
            Authentication auth = JwtUtil.getAuthentication(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        // 从Header/Auth中解析JWT
        return "122222";
    }

    private boolean validateToken(String token) {
        // 验证JWT有效性
        return true;
    }
}

