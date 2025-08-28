package com.example.authservice.common.service;

public interface RedisService {

    /**
     * redis新增string
     * @param key
     * @param value
     * @param expirationTime
     */
    void addString2Redis(String key,String value,Long expirationTime);

    /**
     * 根据key获取
     * @param key
     * @return
     */

    String getStringByKey(String key);
}
