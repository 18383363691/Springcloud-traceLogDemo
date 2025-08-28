package com.example.gateway.filter;

import com.example.gateway.config.JwtResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.reactive.ReactiveLoadBalancer;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @ClassName：JwtAuthFilter
 * @Author: xuli
 * @Date: 2025/8/27 23:50
 * @Description: JWT过滤器，接口调用是校验token并设置traceId
 */
@Component
public class JwtAuthFilter implements GlobalFilter {
    private final ReactiveLoadBalancer.Factory<ServiceInstance> loadBalancerFactory;
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);
    private final static String TRACE_HEADER="X-Trace-Id";


    private LoadBalancerClient loadBalancerClient;
    private final WebClient webClient;
    public JwtAuthFilter(ReactiveLoadBalancer.Factory<ServiceInstance> loadBalancerFactory
            ,WebClient.Builder webClientBuilder,LoadBalancerClient loadBalancerClient){
        this.loadBalancerFactory = loadBalancerFactory;
        this.webClient = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(10))
                                .keepAlive(true)
                )).build();
        this.loadBalancerClient=loadBalancerClient;
    }
@Override
public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    ReactiveLoadBalancer<ServiceInstance> loadBalancer =  loadBalancerFactory.getInstance("auth-service");//获取实际地址
    ServerHttpRequest request = exchange.getRequest();
    String path = exchange.getRequest().getURI().getPath();
    if("/auth/login".equals(path)){//如果是登录接口直接放行
        //增加全局traceId
        String  traceId= UUID.randomUUID().toString();
        MDC.put("traceId",traceId);
        //traceId设置在请求头中
        ServerHttpRequest mutatedRequest = exchange.getRequest()
                .mutate()
                .header("X-Trace-Id",traceId)
                .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }
    String loginName = extractLoginName(request);
    String token = extractToken(request);
    return Flux.from(loadBalancer.choose())
            .take(1)
            .single()
            .flatMap(response->{
                ServiceInstance instance = response.getServer();//获取返回的实例
                if(instance!=null){
                    logger.info("获取到实例地址"+instance.getUri());
                }
                //生成traceId
                String  traceId= UUID.randomUUID().toString();
                MDC.put("traceId",traceId);

                //调用校验token接口
                return webClient.get()
                        .uri( instance.getUri()+"/auth/validateToken")
                        .header(HttpHeaders.AUTHORIZATION,token)
                        .header("X-User-Id",loginName)
                        .header("Content-Type","application/json")
                        .header("X-Trace-Id",traceId)
                        .retrieve()
                        .bodyToMono(JwtResponse.class)//设置返回类型，与接口返回类型一直
                        .flatMap(jwtResponse -> {
                            if(!jwtResponse.isExpiration()){//获取返回结果
                                logger.info("接口校验失败，返回"+jwtResponse.isExpiration()+"请确认token是否过期");
                            }
                            if (jwtResponse.isExpiration()) {//校验通过，调用请求的接口
                                ServerHttpRequest mutatedRequest = exchange.getRequest()
                                        .mutate()
                                        .header("X-User-Id", loginName)
                                        .header("Authorization")
                                        .header("X-Trace-Id",traceId)
                                        .build();
                                logger.info(instance.getUri()+"/auth/validateToken"+"校验成功");
                                return chain.filter(exchange.mutate().request(mutatedRequest).build());
                            }
                            return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED));//失败返回401
                        });
            })
            .onErrorResume(e -> {//异常处理
                 logger.error(e.getMessage());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            });

}

    /**
     * 未授权设置401
     * @param exchange
     * @param error
     * @return
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String error) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    /**
     * 获取token
     * @param request
     * @return
     */
    private String extractToken(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        List<String> list = headers.get("Authorization");
        if(!CollectionUtils.isEmpty(list)){
            String string = list.get(0);
            return !string.isBlank()?string.replaceAll("Bearer ", ""):"";
        }
        return "";
    }

    /**
     * 获取登录名
     * @param request
     * @return
     */
    private String extractLoginName(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        List<String> list = headers.get("X-User-Id");
        if(!CollectionUtils.isEmpty(list)){
            String string = list.get(0);
            return !string.isBlank()?string:"";
        }
        return "";
    }

}
