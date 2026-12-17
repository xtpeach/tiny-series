package com.xtpeach.tiny.file.module.sso.model.credential;

import com.xtpeach.tiny.file.module.sso.model.response.SsoTestResult;

/**
 * SSO 测试登录一次性凭证载荷。
 */
public record SsoTestCredential(SsoTestResult result) {
}