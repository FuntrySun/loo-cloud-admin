package com.loo.gateway.filter;

import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Sa-Token网关鉴权配置
 *
 * @author loo-cloud
 * @since 2024-01-01
 */
@Configuration
public class AuthFilter {

    /**
     * 注册Sa-Token全局过滤器
     */
    @Bean
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                // 拦截所有路径
                .addInclude("/**")
                // 开放路径（不需要认证）
                .addExclude("/api/auth/login")
                .addExclude("/api/auth/logout")
                // 鉴权规则
                .setAuth(obj -> {
                    // 登录校验 - 拦截所有路由，并排除/api/auth/login等开放路径
                    SaRouter.match("/**")
                            .notMatch("/api/auth/login")
                            .notMatch("/api/auth/logout")
                            .check(r -> StpUtil.checkLogin());
                })
                // 异常处理
                .setError(e -> {
                    return SaResult.error(e.getMessage());
                });
    }
}
