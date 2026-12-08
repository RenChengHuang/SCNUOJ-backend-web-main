package com.scnuoj.gateway.filter;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.AntPathMatcher;
import com.scnuoj.gateway.config.AuthProperties;
import com.scnuoj.gateway.utils.JwtTool;
import common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(AuthProperties.class)
public class AuthGatewayFilterFactory extends AbstractGatewayFilterFactory<Object> {

    private final JwtTool jwtTool;
    private final AuthProperties authProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    @Override
    public GatewayFilter apply(Object config) {
        return new GatewayFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
                // 获取request
                ServerHttpRequest request = exchange.getRequest();

                // 使用hutools工具包判断是否在白名单中
                if(checkExclude(String.valueOf(request.getPath()))){
                    return chain.filter(exchange);
                }

                // 获取请求头 中校验的token
                String token = null;
                List<String> headers = request.getHeaders().get("token");
                if(CollUtil.isNotEmpty(headers)){
                    token = headers.get(0);
                }
                // 校验token
                Map<String, Object> claims = null;
                try{
                    claims = jwtTool.parseToken(token);
                }catch(UnauthorizedException e){

                    ServerHttpResponse response = exchange.getResponse();
                    response.setStatusCode(HttpStatus.UNAUTHORIZED);
                    return response.setComplete();
                }
                String path = request.getPath().pathWithinApplication().value();
                String role = String.valueOf(claims.get("role"));
                if (!java.util.Set.of("1", "2").contains(role) && !canAccess(path, request.getMethod().name(), role)) {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                }
                // Replace identity headers with claims verified by this gateway.
                Map<String, Object> finalClaims = claims;
                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                        .headers(httpHeaders -> {
                            httpHeaders.set("userId", String.valueOf(finalClaims.get("userId")));
                            httpHeaders.set("role", role);
                        })
                        .build();
                ServerWebExchange ex = exchange.mutate()
                        .request(mutatedRequest)
                        .build();
                return chain.filter(ex);
            }
        };
    }
    private boolean canAccess(String path, String method, String role) {
        return switch (method + " " + path) {
            case "POST /api/scnuoj-contest/contest/list", "POST /api/scnuoj-contest/board/show", "POST /api/scnuoj-contest/coach",
                 "POST /api/scnuoj-contest/regular/contest/problems",
                 "POST /api/scnuoj-contest/regular/contest/problem/basic-calculation",
                 "GET /api/scnuoj-contest/contest/query/basic-contest-info-for-user",
                 "GET /api/scnuoj-contest/get/problem/content",
                 "GET /api/scnuoj-contest/regular/contest/submissions",
                 "GET /api/scnuoj-contest/regular/contest/options/language",
                 "GET /api/scnuoj-contest/regular/contest/options/problem",
                 "GET /api/scnuoj-contest/regular/contest/logout",
                 "GET /api/scnuoj-user/user/userinfo",
                 "PUT /api/scnuoj-user/user/update" -> true;
            case "POST /api/scnuoj-contest/submit", "GET /api/scnuoj-contest/attempts",
                 "GET /api/scnuoj-contest/board/events", "GET /api/scnuoj-contest/attempt" -> "0".equals(role) || "3".equals(role);
            default -> false;
        };
    }

    private boolean checkExclude(String path){
        List<String> excludePaths = authProperties.getExcludePaths();
        for(String str : excludePaths){
            if(str.equals(path)){
                return true;
            }
        }
        return false;
    }
}
