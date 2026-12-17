package com.xtpeach.tiny.file.core.exception.status;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;

/**
 * 请求资源不存在的异常，对应 HTTP 404。
 *
 * @author zhaojun
 */
public class NotFoundAccessException extends BizException {

    public NotFoundAccessException(ErrorCode errorCode) {
        super(errorCode);
    }

}