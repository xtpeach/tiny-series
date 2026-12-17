package com.xtpeach.tiny.file.core.exception.biz;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import lombok.Getter;

/**
 * 获取预览文件内容失败时的异常。
 *
 * @author zhaojun
 */
@Getter
public class GetPreviewTextContentBizException extends BizException {

    /**
     * 获取预览文件的 URL
     */
    private final String url;

    public GetPreviewTextContentBizException(String url, Throwable cause) {
        super(ErrorCode.SYSTEM_ERROR, cause);
        this.url = url;
    }

}