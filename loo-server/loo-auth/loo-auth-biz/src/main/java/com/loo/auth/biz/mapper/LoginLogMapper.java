package com.loo.auth.biz.mapper;

import com.loo.auth.biz.entity.LoginLog;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志Mapper
 *
 * @author Loo
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
