package com.example.authservice.common.instant;

import java.util.concurrent.TimeUnit;

/**
 * @ClassName：CommonInstant
 * @Author: xuli
 * @Date: 2025/8/27 18:32
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
public class CommonInstant {
    public static String JWT_PRE_FIX="jwt:user:";
    public static Long JWT_EXPIRATION_TIME=60L;
    public static TimeUnit JWT_DEFAULT_TIME_UNIT=TimeUnit.SECONDS;
}
