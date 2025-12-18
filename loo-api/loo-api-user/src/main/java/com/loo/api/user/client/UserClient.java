package com.loo.api.user.client;

import com.loo.api.user.dto.response.UserResponse;
import com.loo.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 用户服务Feign客户端
 *
 * @author Loo
 */
@FeignClient(name = "loo-user-service", path = "/api/user")
public interface UserClient {

    /**
     * 根据用户ID查询用户
     */
    @GetMapping("/{id}")
    Result<UserResponse> getUserById(@PathVariable("id") Long id);

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    Result<UserResponse> getUserByUsername(@PathVariable("username") String username);
}
