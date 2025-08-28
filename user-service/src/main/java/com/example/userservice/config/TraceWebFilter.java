package com.example.userservice.config;


import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * @ClassName：TraceWebFilter
 * @Author: xuli
 * @Date: 2025/8/28 15:54
 * @Description: 全局跟踪过滤器，用于接收gateway 请求header中的traceId
 */
@Component
public class TraceWebFilter implements WebFilter {
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return Mono.defer(()->{

            String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
            return chain.filter(exchange)
                    .contextWrite(ctx->ctx.put("traceId", traceId))
                    .doOnEach(sinal->{
                        if(sinal.isOnComplete()){
                            MDC.put("traceId",traceId);//设置在slf4j的日志对象中
                        }
                    });

        });
    }
}
