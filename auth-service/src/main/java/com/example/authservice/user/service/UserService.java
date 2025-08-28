package com.example.authservice.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.authservice.user.entity.User;
import com.example.authservice.user.entity.UserDto;

public interface UserService  extends IService<User> {

    User findUserByUsername(String userName);
}
