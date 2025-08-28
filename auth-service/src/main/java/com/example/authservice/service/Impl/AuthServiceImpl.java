package com.example.authservice.service.Impl;

import com.example.authservice.common.instant.CommonInstant;
import com.example.authservice.common.service.RedisService;
import com.example.authservice.entity.JwtResponse;
import com.example.authservice.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName：AuthServiceImpl
 * @Author: xuli
 * @Date: 2025/8/27 18:23
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private RedisService redisService;
    @Override
    public JwtResponse validToken(String token, String loginName) {
        //根据用户标识从redis中获取token
        String key= CommonInstant.JWT_PRE_FIX+loginName;
        String stringByKey = redisService.getStringByKey(key);
        String errorMsg="";
        boolean reult=true;
        if(stringByKey.isBlank()||!stringByKey.equals(token)){
            if(stringByKey.isBlank()){//token过期
                errorMsg="token not found please reLogin";
            }else {//token与redis的token不一致
                errorMsg="token not correct";
            }
            reult= false;
        }

        return new JwtResponse(token,reult,errorMsg);
    }

    @Override
    public boolean refreshToken(String token,String loginName) {
        String key= CommonInstant.JWT_PRE_FIX+loginName;
        String stringByKey = redisService.getStringByKey(key);
        try {
            redisService.addString2Redis(key,stringByKey,CommonInstant.JWT_EXPIRATION_TIME);
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
