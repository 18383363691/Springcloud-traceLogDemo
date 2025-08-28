package com.example.authservice.user.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.authservice.user.entity.User;
import com.example.authservice.user.entity.UserDto;
import com.example.authservice.user.mapper.UserMapper;
import com.example.authservice.user.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @ClassName：UserServiceImpl
 * @Author: xuli
 * @Date: 2025/8/26 22:29
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper,User> implements UserService {
    @Override
    public User findUserByUsername(String userName) {
        QueryWrapper<User> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("login_name", userName);
        return baseMapper.selectOne(queryWrapper);
    }
}
