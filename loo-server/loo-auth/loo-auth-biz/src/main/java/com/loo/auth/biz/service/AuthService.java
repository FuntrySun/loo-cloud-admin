package com.loo.auth.biz.service;

import com.loo.api.auth.dto.request.LoginRequest;
import com.loo.api.auth.dto.response.LoginResponse;

/**
 * 认证服务接口
 *
 * @author loo-cloud
 * @since 2024-01-01
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录响应（包含Token和用户信息）
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 刷新Token
     *
     * @return 新的Token
     */
    String refresh();

    /**
     * 验证Token
     *
     * @param token Token
     * @return 用户ID
     */
    Long validateToken(String token);
}
