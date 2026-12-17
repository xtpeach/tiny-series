package com.xtpeach.tiny.file.module.sso.model.request;

import com.xtpeach.tiny.file.module.sso.model.enums.SsoProtocolType;
import com.xtpeach.tiny.file.module.sso.model.enums.SsoUnboundPolicy;
import lombok.Data;

/**
 * SSO 服务商配置的局部更新补丁。省略的字段保留原值。
 */
@Data
public class PatchSsoConfigRequest {

    private String provider;

    private String name;

    private String icon;

    private String clientId;

    private String clientSecret;

    private String weworkCorpId;

    private String weworkAgentId;

    private String weworkCorpSecret;

    private String authUrl;

    private String tokenUrl;

    private String userInfoUrl;

    private String scope;

    private SsoProtocolType protocolType;

    private String issuer;

    private String discoveryUrl;

    private String jwksUrl;

    private String subjectField;

    private String displayNameField;

    private String usernameField;

    private String emailField;

    private String avatarField;

    private SsoUnboundPolicy unboundPolicy;

    private Boolean identityConfigConfirmed;

    private Boolean enabled;

}