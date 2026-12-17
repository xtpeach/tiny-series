package com.xtpeach.tiny.file.module.registration.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.exception.core.SystemException;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.mail.service.MailConfigService;
import com.xtpeach.tiny.file.module.registration.model.request.UpdateRegistrationConfigRequest;
import com.xtpeach.tiny.file.module.registration.model.result.RegistrationConfigResult;
import com.xtpeach.tiny.file.module.user.service.login.TurnstileVerifyService;
import com.xtpeach.tiny.file.module.user.service.login.TurnstileVerifyService.TurnstileConfig;
import com.xtpeach.tiny.file.module.user.util.LoginEntryPathUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 注册功能配置管理。
 */
@Service
public class RegistrationConfigService {

    private static final String TURNSTILE_CONFIG_ACTION = "registration_config";

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private MailConfigService mailConfigService;

    @Resource
    private TurnstileVerifyService turnstileVerifyService;

    /**
     * 获取管理员注册配置。
     *
     * @return  注册配置
     */
    public RegistrationConfigResult getAdminConfig() {
        return buildResult(systemConfigService.getSystemConfig(), true);
    }

    /**
     * 获取前台注册配置。
     *
     * @param   entry
     *          安全登录入口
     * @return  前台注册配置
     */
    public RegistrationConfigResult getPublicConfig(String entry) {
        SystemConfigDTO config = systemConfigService.getSystemConfig();
        RegistrationConfigResult result = buildResult(config, false);
        if (!LoginEntryPathUtils.matchesSecureLoginEntry(config.getSecureLoginEntry(), entry)) {
            result.setRegistrationEnabled(false);
        }
        return result;
    }

    /**
     * 更新注册配置。
     *
     * @param   request
     *          注册配置请求
     * @param   clientIp
     *          操作管理员客户端 IP
     */
    public void updateConfig(UpdateRegistrationConfigRequest request, String clientIp) {
        SystemConfigDTO update = new SystemConfigDTO();
        applyConfig(request, clientIp, update);
        systemConfigService.updateSystemConfig(update);
    }

    private void applyConfig(UpdateRegistrationConfigRequest request, String clientIp, SystemConfigDTO update) {
        if (Boolean.TRUE.equals(request.getRegistrationEmailVerificationEnabled())
                && !Boolean.TRUE.equals(mailConfigService.getConfigResult().getConfigured())) {
            throw new BizException(ErrorCode.BIZ_MAIL_CONFIG_INVALID);
        }
        SystemConfigDTO current = systemConfigService.getSystemConfig();
        TurnstileConfig currentTurnstile = new TurnstileConfig(
                Boolean.TRUE.equals(current.getRegistrationTurnstileEnabled()),
                current.getRegistrationTurnstileSiteKey(), current.getRegistrationTurnstileSecretKey());
        TurnstileConfig turnstile = new TurnstileConfig(
                request.getRegistrationTurnstileEnabled() == null
                        ? currentTurnstile.enabled()
                        : Boolean.TRUE.equals(request.getRegistrationTurnstileEnabled()),
                request.getRegistrationTurnstileSiteKey() == null
                        ? currentTurnstile.siteKey()
                        : request.getRegistrationTurnstileSiteKey(),
                resolveTurnstileSecretKey(request, current));
        if (turnstile.enabled()
                && (StringUtils.isBlank(turnstile.siteKey()) || StringUtils.isBlank(turnstile.secretKey()))) {
            throw new BizException(ErrorCode.BIZ_TURNSTILE_CONFIG_INVALID);
        }
        turnstileVerifyService.verifyConfigIfChanged(currentTurnstile, turnstile,
                request.getRegistrationTurnstileToken(), clientIp, TURNSTILE_CONFIG_ACTION);
        update.setRegistrationEnabled(request.getRegistrationEnabled());
        update.setRegistrationEmailVerificationEnabled(request.getRegistrationEmailVerificationEnabled());
        update.setRegistrationInviteRequired(request.getRegistrationInviteRequired());
        update.setRegistrationImageCaptchaEnabled(request.getRegistrationImageCaptchaEnabled());
        update.setRegistrationTurnstileEnabled(request.getRegistrationTurnstileEnabled());
        if (request.getRegistrationTurnstileSiteKey() != null) {
            update.setRegistrationTurnstileSiteKey(turnstile.siteKey());
        }
        if (Boolean.TRUE.equals(request.getClearRegistrationTurnstileSecretKey())
                || StringUtils.isNotBlank(request.getRegistrationTurnstileSecretKey())) {
            update.setRegistrationTurnstileSecretKey(turnstile.secretKey());
        }
        update.setRegistrationEmailCodeExpireMinutes(request.getRegistrationEmailCodeExpireMinutes());
        update.setRegistrationEmailCodeResendSeconds(request.getRegistrationEmailCodeResendSeconds());
    }

    /**
     * 校验注册已开启且请求入口匹配安全登录入口，任一不满足均按注册关闭处理，避免向错误入口暴露注册状态。
     *
     * @param   config
     *          系统配置
     * @param   entry
     *          请求入口
     */
    public void requireRegistrationAvailable(SystemConfigDTO config, String entry) {
        if (!Boolean.TRUE.equals(config.getRegistrationEnabled())
                || !LoginEntryPathUtils.matchesSecureLoginEntry(config.getSecureLoginEntry(), entry)) {
            throw new BizException(ErrorCode.BIZ_REGISTRATION_DISABLED);
        }
    }

    private RegistrationConfigResult buildResult(SystemConfigDTO config, boolean includeMailState) {
        RegistrationConfigResult result = new RegistrationConfigResult();
        result.setRegistrationEnabled(Boolean.TRUE.equals(config.getRegistrationEnabled()));
        result.setRegistrationEmailVerificationEnabled(Boolean.TRUE.equals(config.getRegistrationEmailVerificationEnabled()));
        result.setRegistrationInviteRequired(Boolean.TRUE.equals(config.getRegistrationInviteRequired()));
        result.setRegistrationImageCaptchaEnabled(Boolean.TRUE.equals(config.getRegistrationImageCaptchaEnabled()));
        result.setRegistrationTurnstileEnabled(Boolean.TRUE.equals(config.getRegistrationTurnstileEnabled()));
        if (includeMailState || Boolean.TRUE.equals(config.getRegistrationTurnstileEnabled())) {
            result.setRegistrationTurnstileSiteKey(config.getRegistrationTurnstileSiteKey());
        }
        result.setRegistrationEmailCodeExpireMinutes(config.getRegistrationEmailCodeExpireMinutes());
        result.setRegistrationEmailCodeResendSeconds(config.getRegistrationEmailCodeResendSeconds());
        if (includeMailState) {
            result.setMailConfigured(mailConfigService.getConfigResult().getConfigured());
            result.setRegistrationTurnstileSecretConfigured(
                    StringUtils.isNotBlank(config.getRegistrationTurnstileSecretKey()));
        }
        return result;
    }

    private String resolveTurnstileSecretKey(UpdateRegistrationConfigRequest request,
                                              SystemConfigDTO current) {
        if (Boolean.TRUE.equals(request.getClearRegistrationTurnstileSecretKey())) {
            return "";
        }
        if (StringUtils.isNotBlank(request.getRegistrationTurnstileSecretKey())) {
            return request.getRegistrationTurnstileSecretKey();
        }
        return current.getRegistrationTurnstileSecretKey();
    }

    /**
     * 获取验证码过期分钟数；配置值缺失时抛出异常，取值范围由更新请求校验。
     *
     * @param   config
     *          系统配置
     * @return  验证码过期分钟数
     */
    public int resolveExpireMinutes(SystemConfigDTO config) {
        Integer value = config.getRegistrationEmailCodeExpireMinutes();
        if (value == null) {
            throw new SystemException(ErrorCode.SYSTEM_ERROR.getCode(), "注册邮箱验证码有效期配置无效: " + value);
        }
        return value;
    }

    /**
     * 获取验证码重发间隔秒数；配置值缺失时抛出异常，取值范围由更新请求校验。
     *
     * @param   config
     *          系统配置
     * @return  验证码重发间隔秒数
     */
    public int resolveResendSeconds(SystemConfigDTO config) {
        Integer value = config.getRegistrationEmailCodeResendSeconds();
        if (value == null) {
            throw new SystemException(ErrorCode.SYSTEM_ERROR.getCode(), "注册邮箱验证码重发间隔配置无效: " + value);
        }
        return value;
    }

}