package com.xtpeach.tiny.file.core.exception.biz;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;

/**
 * @author zhaojun
 */
public class CorsBizException extends BizException {

    public CorsBizException(String message, Throwable cause) {
        super(ErrorCode.SYSTEM_ERROR, message, cause);
    }

}