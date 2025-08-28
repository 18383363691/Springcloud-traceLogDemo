package com.example.authservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@SpringBootTest
class AuthServiceApplicationTests {
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private RedisTemplate redisTemplate;

	@Test
	void contextLoads() {
	/*	String password="123456";
		String encode = passwordEncoder.encode(password);
		System.out.println(encode);

		byte[] keyBytes = new byte[32]; // 32字节=256位
		new SecureRandom().nextBytes(keyBytes);
		System.out.println(new String(keyBytes, StandardCharsets.UTF_8));
		SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
		System.out.println(key.getAlgorithm());*/
		redisTemplate.opsForValue().set("jwt-zhangsan","1212222222222",120, TimeUnit.SECONDS);
		Object object = redisTemplate.opsForValue().get("jwt:user:zhangsan");
		System.out.println(object.toString());


	}

	@Test
	void test(){
		Object object = redisTemplate.opsForValue().get("jwt:user:zhangsan");
		System.out.println(object.toString());
	}

}
