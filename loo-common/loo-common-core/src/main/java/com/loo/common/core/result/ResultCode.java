package com.loo.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 *
 * @author Loo
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 客户端错误
     */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "数据冲突"),
    UNPROCESSABLE_ENTITY(422, "请求参数校验失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    /**
     * 服务端错误
     */
    SERVER_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),

    /**
     * 业务错误（自定义）
     */
    BUSINESS_ERROR(600, "业务处理失败"),
    USER_NOT_FOUND(601, "用户不存在"),
    USER_LOCKED(602, "用户已被锁定"),
    USER_DISABLED(603, "用户已被禁用"),
    USERNAME_EXISTS(604, "用户名已存在"),
    PASSWORD_ERROR(605, "密码错误"),
    TOKEN_INVALID(606, "Token无效或已过期"),
    TOKEN_EXPIRED(607, "Token已过期"),
    VERIFICATION_CODE_ERROR(608, "验证码错误"),
    PERMISSION_DENIED(609, "权限不足");

    /**
     * 响应码
     */
    private final Integer code;

    /**
     * 响应消息
     */
    private final String message;
}
