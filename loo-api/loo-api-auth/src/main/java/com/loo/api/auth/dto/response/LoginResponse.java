package com.loo.api.auth.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应DTO
 *
 * @author Loo
 */
@Data
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Token
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 真实姓名
     */
    private String realName;
}
