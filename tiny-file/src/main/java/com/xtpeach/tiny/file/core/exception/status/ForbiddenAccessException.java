package com.xtpeach.tiny.file.core.exception.status;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;

/**
 * 已认证用户无权访问资源的异常，对应 HTTP 403。
 *
 * @author zhaojun
 */
public class ForbiddenAccessException extends BizException {

    public ForbiddenAccessException(ErrorCode errorCode) {
        super(errorCode);
    }

}