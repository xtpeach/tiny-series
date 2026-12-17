package com.xtpeach.tiny.file.module.registration.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.user.model.result.LoginVerifyImgResult;
import com.xtpeach.tiny.file.module.user.service.login.ImgVerifyCodeService;
import com.xtpeach.tiny.file.module.user.service.login.TurnstileVerifyService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 注册请求的人机校验服务。
 */
@Service
public class RegistrationSecurityService {

    private static final String TURNSTILE_REGISTER_ACTION = "register";

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private RegistrationConfigService registrationConfigService;

    @Resource
    private ImgVerifyCodeService imgVerifyCodeService;

    @Resource
    private TurnstileVerifyService turnstileVerifyService;

    /**
     * 生成注册图片验证码。
     *
     * @param   entry
     *          安全登录入口
     * @return  图片验证码
     */
    public LoginVerifyImgResult generateCaptcha(String entry) {
        SystemConfigDTO config = loadAvailableConfig(entry);
        if (!Boolean.TRUE.equals(config.getRegistrationImageCaptchaEnabled())) {
            throw new BizException(ErrorCode.BIZ_REGISTRATION_DISABLED);
        }
        return imgVerifyCodeService.generatorCaptcha();
    }

    /**
     * 校验发送注册邮件请求的人机验证信息。
     *
     * @param   entry
     *          安全登录入口
     * @param   captchaUUID
     *          图片验证码 UUID
     * @param   captchaCode
     *          图片验证码
     * @param   turnstileToken
     *          Turnstile Token
     * @param   clientIp
     *          客户端 IP
     */
    public void verifyForEmailCode(String entry, String captchaUUID, String captchaCode,
                                   String turnstileToken, String clientIp) {
        SystemConfigDTO config = loadAvailableConfig(entry);
        if (Boolean.TRUE.equals(config.getRegistrationEmailVerificationEnabled())) {
            verifyEnabledFactors(config, captchaUUID, captchaCode, turnstileToken, clientIp);
        }
    }

    /**
     * 校验最终注册请求的人机验证信息。
     *
     * @param   entry
     *          安全登录入口
     * @param   captchaUUID
     *          图片验证码 UUID
     * @param   captchaCode
     *          图片验证码
     * @param   turnstileToken
     *          Turnstile Token
     * @param   clientIp
     *          客户端 IP
     */
    public void verifyForRegistration(String entry, String captchaUUID, String captchaCode,
                                      String turnstileToken, String clientIp) {
        SystemConfigDTO config = loadAvailableConfig(entry);
        if (!Boolean.TRUE.equals(config.getRegistrationEmailVerificationEnabled())) {
            verifyEnabledFactors(config, captchaUUID, captchaCode, turnstileToken, clientIp);
        }
    }

    private void verifyEnabledFactors(SystemConfigDTO config, String captchaUUID, String captchaCode,
                                      String turnstileToken, String clientIp) {
        if (Boolean.TRUE.equals(config.getRegistrationImageCaptchaEnabled())) {
            imgVerifyCodeService.checkAndRemoveCaptcha(captchaUUID, captchaCode);
        }
        if (Boolean.TRUE.equals(config.getRegistrationTurnstileEnabled())) {
            turnstileVerifyService.verify(config.getRegistrationTurnstileSiteKey(),
                    config.getRegistrationTurnstileSecretKey(), turnstileToken,
                    clientIp, TURNSTILE_REGISTER_ACTION);
        }
    }

    private SystemConfigDTO loadAvailableConfig(String entry) {
        SystemConfigDTO config = systemConfigService.getSystemConfig();
        registrationConfigService.requireRegistrationAvailable(config, entry);
        return config;
    }

}