package com.xtpeach.tiny.file.module.user.service;

import com.xtpeach.tiny.file.core.filter.CurrentUserIdProvider;
import com.xtpeach.tiny.file.module.user.util.ZFileAuthUtil;
import org.springframework.stereotype.Component;

/**
 * 当前请求用户 ID 提供者实现, 委托 {@link ZFileAuthUtil} 从请求上下文解析用户身份.
 *
 * @author zhaojun
 */
@Component
public class CurrentUserIdProviderImpl implements CurrentUserIdProvider {

    @Override
    public Integer getCurrentUserId() {
        return ZFileAuthUtil.getCurrentUserId();
    }

}