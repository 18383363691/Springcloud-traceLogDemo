package com.example.authservice.common.service;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @ClassName：RedisServiceImpl
 * @Author: xuli
 * @Date: 2025/8/27 18:09
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Service
public class RedisServiceImpl implements RedisService{

    @Autowired
    private StringRedisTemplate redisTemplate;
    @Override
    public void addString2Redis(String key, String value, Long expirationTime) {
        redisTemplate.opsForValue().set(key,value,expirationTime, TimeUnit.SECONDS);
    }

    @Override
    public String getStringByKey(String key) {
        Object object = redisTemplate.opsForValue().get(key);
        return null==object?"":object.toString();
    }
}
