package com.example.authservice.controller;

import com.example.authservice.common.instant.CommonInstant;
import com.example.authservice.common.service.RedisService;
import com.example.authservice.entity.JwtResponse;
import com.example.authservice.service.AuthService;
import com.example.authservice.user.entity.UserDto;
import com.example.authservice.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @ClassName：AuthController
 * @Author: xuli
 * @Date: 2025/8/26 21:49
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {
    @Autowired
    private ReactiveAuthenticationManager authenticationManager;
    @Autowired
    private RedisService redisService;
    @Autowired
    private AuthService authService;

    private Logger logger= LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public Mono<ResponseEntity<Map<String, String>>> login(@RequestBody UserDto userDto) {
        return authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(userDto.getLoginName(), userDto.getPassword()))//调用用户名密码校验管理器
                .doOnNext(authenticate -> SecurityContextHolder.getContext().setAuthentication(authenticate))//设置在SecurityContextHolder中
                .flatMap(authenticate -> Mono.justOrEmpty(authenticate.getPrincipal())//判断principal不为空
                        .ofType(String.class)//authenticate.getPrincipal()的类型
                        .map(userDetails -> {//获取返回的UserDetails对象，调用了UserDetailsServiceImpl.findByUsername,是Spring security定义的接口
                            String token=JwtUtil.generateToken(userDetails);//生成token
                            redisService.addString2Redis(CommonInstant.JWT_PRE_FIX +userDto.getLoginName(),token,600L);//存储在redis中
                            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)//返回json格式如{"token":"134444"}
                                    .body(Collections.singletonMap("token",token));
                        }))
                .onErrorResume(BadCredentialsException.class,
                        error -> Mono.just(ResponseEntity.status(401).body(Collections.singletonMap("error","username or password error"))))//异常处理，用户名密码不正确
                .onErrorResume(AuthenticationException.class,
                        e -> Mono.just(ResponseEntity.status(500).body(Collections.singletonMap("error","auth error"))));//后台报错
    }

    /**
     * 校验token是否正确或过期
     * @param request
     * @return
     */
    @GetMapping("/validateToken")
    public JwtResponse validKey(ServerHttpRequest request){
        /**
         * 获取token
         */
        List<String> list = request.getHeaders().get("Authorization");
        String token="";
        if(!CollectionUtils.isEmpty(list)) {
            String string = list.get(0);
            token = !string.isBlank() ? string.replaceAll("Bearer ", "") : "";
        }
        HttpHeaders headers = request.getHeaders();
        /**
         * 获取用户名或者userId等用户标识
         */
        String loginName = "";
        list = headers.get("X-User-Id");
        if(!CollectionUtils.isEmpty(list)){
            String string = list.get(0);
            loginName= !string.isBlank()?string:"";
        }
        logger.info("收到参数,token:"+token,";loginName:"+loginName);
        /**
         * 异常处理
         */
        if(loginName.isBlank()||token.isBlank()){
            logger.info("token or loginName is empty!");
            return new JwtResponse(token,false,"token or loginName is empty");
        }
        /**
         * 校验token是否正确，且与用户匹配
         */
        String error="";
        JwtResponse response=null;
        try {
             response = authService.validToken(token, loginName);

            logger.info(response.getError().isBlank()?"token校验成功":response.getError());
        } catch (Exception e) {
             error = e.getMessage();
            throw new RuntimeException(e);
        }

        return response==null?new JwtResponse(token,false,error):response;

    }
    @GetMapping("/refreshToken")
    public JwtResponse refreshToken(ServerHttpRequest request){
        List<String> list = request.getHeaders().get("Authorization");
        String token="";
        if(!CollectionUtils.isEmpty(list)) {
            String string = list.get(0);
            token = !string.isBlank() ? string.replaceAll("Bearer ", "") : "";
        }
        HttpHeaders headers = request.getHeaders();
        String loginName = "";
        list = headers.get("login-name");
        if(!CollectionUtils.isEmpty(list)){
            String string = list.get(0);
           loginName= !string.isBlank()?string:"";
        }

        if(loginName.isBlank()||token.isBlank()){
            return new JwtResponse(token,false,"token or loginName is empty");
        }
        boolean valided = false;
        String error="";
        try {
            valided = authService.refreshToken(token, loginName);
        } catch (Exception e) {
            error= e.getMessage();
            throw new RuntimeException(e);
        }
        return new JwtResponse(token,valided,error);

    }

}
