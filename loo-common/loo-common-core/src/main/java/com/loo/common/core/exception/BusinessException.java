package com.loo.common.core.exception;

import com.loo.common.core.result.ResultCode;

/**
 * 业务异常
 *
 * @author Loo
 */
public class BusinessException extends BaseException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode);
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(resultCode, message);
    }

    public BusinessException(Integer code, String message) {
        super(code, message);
    }
}
