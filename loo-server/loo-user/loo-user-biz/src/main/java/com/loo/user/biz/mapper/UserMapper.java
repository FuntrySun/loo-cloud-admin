package com.loo.user.biz.mapper;

import com.loo.user.biz.entity.User;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 *
 * @author Loo
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
