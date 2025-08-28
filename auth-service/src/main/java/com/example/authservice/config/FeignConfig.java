package com.example.authservice.config;

import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName：FeignConfig
 * @Author: xuli
 * @Date: 2025/8/28 15:45
 * @Description: Feign配置全局traceId
 */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(){
        return requestTemplate -> {
            String traceId= MDC.get("traceId");
            if(traceId!=null){
                requestTemplate.header("X-Trace-Id",traceId);
            }
        };
    }

}
