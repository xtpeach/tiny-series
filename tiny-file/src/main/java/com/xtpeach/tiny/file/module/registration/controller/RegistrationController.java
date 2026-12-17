package com.xtpeach.tiny.file.module.registration.controller;

import com.xtpeach.tiny.file.core.annotation.ApiLimit;
import com.xtpeach.tiny.file.core.util.AjaxJson;
import com.xtpeach.tiny.file.core.util.ClientIpUtils;
import com.xtpeach.tiny.file.module.registration.model.request.RegisterUserRequest;
import com.xtpeach.tiny.file.module.registration.model.request.SendRegistrationEmailCodeRequest;
import com.xtpeach.tiny.file.module.registration.model.result.RegisterUserResult;
import com.xtpeach.tiny.file.module.registration.model.result.RegistrationConfigResult;
import com.xtpeach.tiny.file.module.registration.service.RegistrationConfigService;
import com.xtpeach.tiny.file.module.registration.service.RegistrationEmailCodeService;
import com.xtpeach.tiny.file.module.registration.service.RegistrationSecurityService;
import com.xtpeach.tiny.file.module.registration.service.RegistrationService;
import com.xtpeach.tiny.file.module.user.model.result.LoginVerifyImgResult;
import com.xtpeach.tiny.file.module.user.service.login.PasswordTransferCryptoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户注册")
@RestController
@RequestMapping("/api/register")
public class RegistrationController {

    @Resource
    private RegistrationConfigService registrationConfigService;

    @Resource
    private RegistrationEmailCodeService registrationEmailCodeService;

    @Resource
    private RegistrationService registrationService;

    @Resource
    private RegistrationSecurityService registrationSecurityService;

    @Resource
    private PasswordTransferCryptoService passwordTransferCryptoService;

    @GetMapping("/config")
    @Operation(summary = "获取注册配置")
    public AjaxJson<RegistrationConfigResult> getConfig(
            @RequestParam(value = "entry", required = false, defaultValue = "") String entry) {
        return AjaxJson.getSuccessData(registrationConfigService.getPublicConfig(entry));
    }

    @GetMapping("/captcha")
    @Operation(summary = "获取注册图片验证码")
    public AjaxJson<LoginVerifyImgResult> captcha(
            @RequestParam(value = "entry", required = false, defaultValue = "") String entry) {
        return AjaxJson.getSuccessData(registrationSecurityService.generateCaptcha(entry));
    }

    @PostMapping("/email-code")
    @ApiLimit(timeout = 60, maxCount = 10)
    @Operation(summary = "发送注册邮箱验证码")
    public AjaxJson<Void> sendEmailCode(@Valid @RequestBody SendRegistrationEmailCodeRequest request) {
        String clientIp = ClientIpUtils.getRequiredClientIp();
        registrationSecurityService.verifyForEmailCode(request.getEntry(), request.getCaptchaUUID(),
                request.getCaptchaCode(), request.getTurnstileToken(), clientIp);
        registrationEmailCodeService.sendCode(request.getEmail(), clientIp, request.getEntry());
        return AjaxJson.getSuccess("验证码已发送");
    }

    @PostMapping
    @ApiLimit(timeout = 60, maxCount = 10)
    @Operation(summary = "注册用户")
    public AjaxJson<RegisterUserResult> register(@Valid @RequestBody RegisterUserRequest request) {
        String clientIp = ClientIpUtils.getRequiredClientIp();
        registrationSecurityService.verifyForRegistration(request.getEntry(), request.getCaptchaUUID(),
                request.getCaptchaCode(), request.getTurnstileToken(), clientIp);
        request.setPassword(passwordTransferCryptoService.decryptIfEncrypted(request.getPassword()));
        request.setConfirmPassword(passwordTransferCryptoService.decryptIfEncrypted(request.getConfirmPassword()));
        return AjaxJson.getSuccess("注册成功",
                registrationService.register(request, clientIp));
    }

}