package com.loo.common.core.constant;

/**
 * 安全相关常量
 *
 * @author Loo
 */
public interface SecurityConstants {

    /**
     * Token请求头
     */
    String TOKEN_HEADER = "Authorization";

    /**
     * Token前缀
     */
    String TOKEN_PREFIX = "Bearer ";

    /**
     * 登录用户ID
     */
    String LOGIN_USER_ID = "login_user_id";

    /**
     * 登录用户名
     */
    String LOGIN_USER_NAME = "login_user_name";

    /**
     * 登录用户真实姓名
     */
    String LOGIN_USER_REAL_NAME = "login_user_real_name";

    /**
     * 用户权限
     */
    String USER_PERMISSIONS = "user_permissions";

    /**
     * 用户角色
     */
    String USER_ROLES = "user_roles";

    /**
     * 验证码缓存前缀
     */
    String CAPTCHA_CODE_KEY = "captcha:code:";

    /**
     * 验证码有效期（分钟）
     */
    Integer CAPTCHA_EXPIRATION = 5;

    /**
     * Token有效期（小时）
     */
    Integer TOKEN_EXPIRATION = 24;

    /**
     * 刷新Token有效期（天）
     */
    Integer REFRESH_TOKEN_EXPIRATION = 7;
}
