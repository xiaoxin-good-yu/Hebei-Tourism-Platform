package com.gateway.filter;

import com.authcommon.domain.LoginUserVO;
import com.common.domain.R;
import com.gateway.config.AuthConfig;
import com.gateway.util.AuthUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.RequestPath;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

import static com.authcommon.constants.JwtConstants.USER_HEADER;


@Component
public class AuthFilter implements GlobalFilter, Ordered {

    private final AuthConfig authConfig;
    private final AuthUtil authUtil;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public AuthFilter(AuthConfig authConfig, AuthUtil authUtil) {
        this.authConfig = authConfig;
        this.authUtil = authUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 获取请求信息
        ServerHttpRequest request = exchange.getRequest();
        RequestPath path = request.getPath();

        // 判断是否需要进行拦截
        if (isExcludedPath(path)) {
            // 不需要拦截，直接放行
            return chain.filter(exchange);
        }

        // 获取token信息
        String token = request.getHeaders().getFirst("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        R<LoginUserVO> r = authUtil.parseToken(token);

        // 4.如果用户是登录状态，尝试更新请求头，传递用户信息
        ServerWebExchange newExchange = exchange;
        if(r.success()){
            String userId = String.valueOf(r.getData().getUserId());
            newExchange = exchange.mutate()
                    .request(builder -> builder.header(USER_HEADER, userId))
                    .build();
        }

        // 5.校验权限
        authUtil.checkAuth(path.toString(), r);

        // 6.放行
        return chain.filter(newExchange);
    }

    private boolean isExcludedPath(RequestPath path) {
        Set<String> excludePath = authConfig.getExcludePath();
        for (String antPath : excludePath) {
            if (antPathMatcher.match(antPath, path.toString())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 1; //过滤器优先级：数字越小优先级越高
    }
}
