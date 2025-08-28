package com.example.authservice.user.service.Impl;

import com.example.authservice.user.entity.User;
import com.example.authservice.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

/**
 * @ClassName：UserDetailsServiceImpl
 * @Author: xuli
 * @Date: 2025/8/26 22:20
 * @Description: 实现ReactiveUserDetailsService的方法，进行用户名密码校验
 */

@Service
public class UserDetailsServiceImpl implements ReactiveUserDetailsService {
    @Autowired
    private UserService userService;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return Mono.just(loadUserByUsername(username));
    }
    private UserDetails loadUserByUsername(String username) {
        User user = userService.findUserByUsername(username);//查询数据库的用户信息
        if(user==null){
            throw new UsernameNotFoundException("user not found");
        }
        return new org.springframework.security.core.userdetails.User(user.getUserName(),user.getPassword(),
                new ArrayList<>()
        );
    }
}
