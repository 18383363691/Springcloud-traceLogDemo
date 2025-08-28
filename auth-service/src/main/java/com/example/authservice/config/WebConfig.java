package com.example.authservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;


/**
 * @ClassName：WebConfig
 * @Author: xuli
 * @Date: 2025/8/27 0:24
 * @Description: web配置
 */

@Configuration
public class WebConfig  implements WebFluxConfigurer {
    /**
     * 跨域设置
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*")
                .allowedHeaders("*");
    }

}