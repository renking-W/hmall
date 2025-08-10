package com.hmall.gateway.filter;

import cn.hutool.core.text.replacer.StrReplacer;
import com.hmall.common.domain.RequestHeader;
import com.hmall.common.exception.UnauthorizedException;
import com.hmall.common.utils.CollUtils;
import com.hmall.gateway.config.AuthProperties;
import com.hmall.gateway.utils.JwtTool;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.hmall.common.domain.RequestHeader.USER_INFO;

@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtTool jwtTool;

    private final AuthProperties authProperties;

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //获取请求信息
        ServerHttpRequest request = exchange.getRequest();
        //判断是否要放行
        if(isEnable(request.getPath().toString()))
        {
            return chain.filter(exchange);
        }
        //获取token
        List<String> authorization = request.getHeaders().get("Authorization");
        String token = null;
        if(!CollUtils.isEmpty(authorization)){
            token=authorization.get(0);
        }
        //校验token
        Long userId = null;
        try {
            userId = jwtTool.parseToken(token);
        }catch (UnauthorizedException e){
            //校验失败返回401
            ServerHttpResponse response = exchange.getResponse();
            response.setRawStatusCode(401);
            return response.setComplete();
        }
        //传递用户信息存入请求头中
        String userInfo = userId.toString();
        ServerWebExchange ex = exchange.mutate()
                .request(builder -> builder.header(USER_INFO,userInfo))
                .build();
        //放行
        return chain.filter(ex);
    }

    private boolean isEnable(String url) {
        for (String excludePath : authProperties.getExcludePaths()) {
            if(antPathMatcher.match(excludePath, url)) return true;
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
