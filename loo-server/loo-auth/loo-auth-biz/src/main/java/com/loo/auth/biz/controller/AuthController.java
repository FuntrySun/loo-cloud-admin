package com.loo.auth.biz.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.loo.api.auth.dto.request.LoginRequest;
import com.loo.api.auth.dto.response.LoginResponse;
import com.loo.auth.biz.service.AuthService;
import com.loo.common.core.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author loo-cloud
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return Result.success(response);
    }

    /**
     * 用户登出
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = StpUtil.getLoginIdAsLong();
        authService.logout(userId);
        return Result.success();
    }

    /**
     * 刷新Token
     *
     * @return 新的Token
     */
    @PostMapping("/refresh")
    public Result<String> refresh() {
        String newToken = authService.refresh();
        return Result.success(newToken);
    }

    /**
     * 验证Token
     *
     * @param token Token
     * @return 用户ID
     */
    @GetMapping("/validate")
    public Result<Long> validateToken(@RequestParam("token") String token) {
        Long userId = authService.validateToken(token);
        return Result.success(userId);
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户ID
     */
    @GetMapping("/current")
    public Result<Long> getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(userId);
    }
}
