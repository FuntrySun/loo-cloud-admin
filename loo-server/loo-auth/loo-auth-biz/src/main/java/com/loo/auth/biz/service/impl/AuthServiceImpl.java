package com.loo.auth.biz.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.loo.api.auth.dto.request.LoginRequest;
import com.loo.api.auth.dto.response.LoginResponse;
import com.loo.api.user.client.UserClient;
import com.loo.api.user.dto.response.UserResponse;
import com.loo.auth.biz.entity.LoginLog;
import com.loo.auth.biz.mapper.LoginLogMapper;
import com.loo.auth.biz.service.AuthService;
import com.loo.common.core.constant.SecurityConstants;
import com.loo.common.core.exception.BusinessException;
import com.loo.common.core.result.Result;
import com.loo.common.core.result.ResultCode;
import com.loo.common.core.util.IpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 *
 * @author loo-cloud
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserClient userClient;
    private final LoginLogMapper loginLogMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        // 1. 调用用户服务获取用户信息
        Result<UserResponse> userResult = userClient.getUserByUsername(username);
        if (userResult.getCode() != ResultCode.SUCCESS.getCode() || userResult.getData() == null) {
            // 记录登录失败日志
            saveLoginLog(null, username, 0);
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        UserResponse user = userResult.getData();

        // 2. 验证用户状态
        if (user.getStatus() == 0) {
            saveLoginLog(user.getId(), username, 0);
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            saveLoginLog(user.getId(), username, 0);
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 4. 生成Token（使用Sa-Token）
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        // 5. 记录登录成功日志
        saveLoginLog(user.getId(), username, 1);

        // 6. 构建登录响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRealName(user.getRealName());

        log.info("用户登录成功: userId={}, username={}", user.getId(), username);
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(Long userId) {
        // 调用Sa-Token登出
        StpUtil.logout(userId);
        log.info("用户登出成功: userId={}", userId);
    }

    @Override
    public String refresh() {
        // 检查当前是否登录
        StpUtil.checkLogin();
        
        // 刷新Token（延长Token有效期）
        StpUtil.renewTimeout(SecurityConstants.TOKEN_EXPIRATION * 3600);
        
        String newToken = StpUtil.getTokenValue();
        log.info("Token刷新成功: userId={}", StpUtil.getLoginId());
        return newToken;
    }

    @Override
    public Long validateToken(String token) {
        try {
            // 获取Token对应的用户ID
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId == null) {
                throw new BusinessException(ResultCode.TOKEN_INVALID);
            }
            return Long.parseLong(loginId.toString());
        } catch (Exception e) {
            log.error("Token验证失败: token={}", token, e);
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
    }

    /**
     * 保存登录日志
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param status   登录状态: 0-失败 1-成功
     */
    private void saveLoginLog(Long userId, String username, Integer status) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(userId);
            loginLog.setUsername(username);
            loginLog.setIp(IpUtil.getClientIp());
            loginLog.setStatus(status);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("保存登录日志失败: username={}, status={}", username, status, e);
        }
    }
}
