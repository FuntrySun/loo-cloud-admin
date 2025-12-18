package com.loo.user.biz.service;

import com.loo.api.user.dto.response.UserResponse;
import com.loo.user.biz.entity.User;

/**
 * 用户服务接口
 *
 * @author Loo
 */
public interface UserService {

    /**
     * 根据ID查询用户
     */
    User getById(Long id);

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 根据ID查询用户响应DTO
     */
    UserResponse getUserResponseById(Long id);

    /**
     * 根据用户名查询用户响应DTO
     */
    UserResponse getUserResponseByUsername(String username);
}
