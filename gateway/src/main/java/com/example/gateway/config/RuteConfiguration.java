package com.example.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;



/**
 * @ClassName：BeanConfig
 * @Author: xuli
 * @Date: 2025/8/26 16:55
 * @Description: 配置网关路由
 */
@Configuration
public class RuteConfiguration {
    @Bean
    public RouteLocator myRoutes(RouteLocatorBuilder builder){
        return builder.routes()
                .route("user-service",p->p.path("/userService/**")//设置路由，以userService开头的都调用user-service服务
                        .filters(f->f.stripPrefix(1))
                        .uri("lb://user-service"))
                .route("auth-service",p->p.path("/authService/**")//设置路由，以authService开头的都调用auth-service服务
                        .filters(f->f.stripPrefix(1))
                        .uri("lb://auth-service")//默认规则lb://服务名，eureka大小写不限，nacos小大写区分
                )
                .build();
    }

}
