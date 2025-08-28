package com.example.authservice.user.service;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @ClassName：UserDetailsService
 * @Author: xuli
 * @Date: 2025/8/26 22:19
 * @Description: 必须描述类做什么事情, 实现什么功能
 */

public interface UserDetailsService {
    UserDetails loadUserByUsername(String username);
}
