package com.loo.common.core.constant;

/**
 * 通用常量
 *
 * @author Loo
 */
public interface CommonConstants {

    /**
     * 成功标记
     */
    Integer SUCCESS = 200;

    /**
     * 失败标记
     */
    Integer FAIL = 500;

    /**
     * 是否删除：0-未删除
     */
    Integer NOT_DELETED = 0;

    /**
     * 是否删除：1-已删除
     */
    Integer DELETED = 1;

    /**
     * 状态：0-禁用
     */
    Integer STATUS_DISABLE = 0;

    /**
     * 状态：1-启用
     */
    Integer STATUS_ENABLE = 1;

    /**
     * UTF-8编码
     */
    String UTF8 = "UTF-8";

    /**
     * GBK编码
     */
    String GBK = "GBK";

    /**
     * 默认密码
     */
    String DEFAULT_PASSWORD = "123456";

    /**
     * 超级管理员ID
     */
    Long SUPER_ADMIN_ID = 1L;
}
