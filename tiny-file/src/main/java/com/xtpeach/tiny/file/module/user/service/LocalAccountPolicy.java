package com.xtpeach.tiny.file.module.user.service;

import com.xtpeach.tiny.file.module.user.model.response.UserDetailResponse;
import com.xtpeach.tiny.file.module.user.model.result.CheckLoginResult;
import org.springframework.stereotype.Component;

/**
 * 所有账号都在本地管理的默认实现，没有其他 {@link ExternalAccountPolicy} 时生效。
 *
 * @author zhaojun
 */
@Component
public class LocalAccountPolicy implements ExternalAccountPolicy {

    @Override
    public boolean isExternallyManaged(Integer userId) {
        return false;
    }

    @Override
    public void requireLocallyManaged(Integer userId) {
    }

    @Override
    public void fillUserDetail(UserDetailResponse response) {
    }

    @Override
    public void fillCheckLogin(CheckLoginResult result, Integer userId) {
    }

}