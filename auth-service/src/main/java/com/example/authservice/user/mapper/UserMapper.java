package com.example.authservice.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.authservice.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * @ClassName：UserMapper
 * @Author: xuli
 * @Date: 2025/8/26 22:24
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
