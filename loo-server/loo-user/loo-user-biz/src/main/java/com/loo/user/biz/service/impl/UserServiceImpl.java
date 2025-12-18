package com.loo.user.biz.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.loo.api.user.dto.response.UserResponse;
import com.loo.common.core.constant.CommonConstants;
import com.loo.common.core.exception.BusinessException;
import com.loo.common.core.result.ResultCode;
import com.loo.user.biz.entity.User;
import com.loo.user.biz.mapper.UserMapper;
import com.loo.user.biz.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现
 *
 * @author Loo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public User getById(Long id) {
        User user = userMapper.selectOneById(id);
        if (user == null || CommonConstants.DELETED.equals(user.getDeleted())) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public User getByUsername(String username) {
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("username", username)
                .eq("deleted", CommonConstants.NOT_DELETED);
        User user = userMapper.selectOneByQuery(wrapper);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public UserResponse getUserResponseById(Long id) {
        User user = getById(id);
        return convertToResponse(user);
    }

    @Override
    public UserResponse getUserResponseByUsername(String username) {
        User user = getByUsername(username);
        return convertToResponse(user);
    }

    /**
     * 转换为响应DTO
     */
    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        BeanUtil.copyProperties(user, response);
        return response;
    }
}
