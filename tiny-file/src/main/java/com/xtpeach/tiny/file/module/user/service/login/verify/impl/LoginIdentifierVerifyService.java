package com.xtpeach.tiny.file.module.user.service.login.verify.impl;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.user.model.entity.User;
import com.xtpeach.tiny.file.module.user.model.request.UserLoginRequest;
import com.xtpeach.tiny.file.module.user.service.UserAccountIdentifierService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 将用户名或邮箱登录标识解析为登录用户。
 */
@Service
public class LoginIdentifierVerifyService {

    @Resource
    private UserAccountIdentifierService userAccountIdentifierService;

    /**
     * 解析登录标识并把请求中的登录标识回填为规范用户名，登录审计日志在登录结束后按请求中的用户名记录。
     *
     * @param   userLoginRequest
     *          登录请求
     * @return  登录标识对应的用户
     */
    public User verify(UserLoginRequest userLoginRequest) {
        User user = userAccountIdentifierService.resolveLoginUser(userLoginRequest.getUsername());
        if (user == null) {
            throw new BizException(ErrorCode.BIZ_LOGIN_ERROR);
        }
        userLoginRequest.setUsername(user.getUsername());
        return user;
    }

}