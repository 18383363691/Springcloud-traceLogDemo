package com.example.authservice.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * @ClassName：TraceWebFilter
 * @Author: ciku
 * @Date: 2025/8/28 15:54
 * @Description: 全局traceFilter,用于从request中获取traceId设置在MDC中
 */
@Component
public class TraceWebFilter implements WebFilter {
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private Logger logger= LoggerFactory.getLogger(TraceWebFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return Mono.defer(()->{
            String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);//获取header里面的traceId
            if(!traceId.isBlank()){
                MDC.put("traceId",traceId);
            }
            return chain.filter(exchange);

        });
    }
}
