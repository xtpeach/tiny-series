package com.xtpeach.tiny.file.module.sso.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 兑换 SSO 测试结果请求。
 */
@Data
public class SsoTestExchangeRequest {

    @NotBlank
    private String code;

}