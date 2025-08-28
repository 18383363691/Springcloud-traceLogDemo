package com.example.authservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

/**
 * @ClassName：SecurityConfig
 * @Author: xuli
 * @Date: 2025/8/26 18:22
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)//禁用csrf
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)//禁用表单登录
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)//禁用基础登录
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/auth/**","/user/**").permitAll()//允许/auth/**所有的
                        .anyExchange().authenticated()//其他都要授权
                )
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint((exchange, ex) ->
                                Mono.fromRunnable(() -> {//设置异常状态
                                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                                }))
                        .accessDeniedHandler((exchange, denied) ->
                                Mono.fromRunnable(() -> {
                                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                                }))
                )
                .build();
    }
    /**
     * 响应式认证管理器（核心组件）
     * @param userDetailsService 实现ReactiveUserDetailsService接口的用户服务
     * @param passwordEncoder 已配置的密码编码器
     * @return 认证处理链，完成凭证验证和权限注入
     */
    @Bean
    public ReactiveAuthenticationManager AuthenticationManager(
            ReactiveUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        return authentication -> {//调用userDetailsService实现校验
            UsernamePasswordAuthenticationToken authToken =
                    (UsernamePasswordAuthenticationToken) authentication;
            return userDetailsService.findByUsername(authToken.getName())
                    .filter(user -> passwordEncoder.matches(
                            authToken.getCredentials().toString(),
                            user.getPassword()
                    ))
                    .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid credentials")))
                    .map(user -> new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            user.getPassword(),
                            user.getAuthorities()
                    ));
        };
    }
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.debug(true);
    }
    /**
     * BCrypt密码编码器（安全必须）
     * @return 强度10的BCrypt实现
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public TraceWebFilter TraceWebFilter() {
        return new TraceWebFilter();
    }
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }


}
