package com.loo.user.biz.controller;

import com.loo.api.user.dto.response.UserResponse;
import com.loo.common.core.result.Result;
import com.loo.user.biz.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 *
 * @author Loo
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserResponseById(id);
        return Result.success(user);
    }

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    public Result<UserResponse> getUserByUsername(@PathVariable String username) {
        UserResponse user = userService.getUserResponseByUsername(username);
        return Result.success(user);
    }
}
