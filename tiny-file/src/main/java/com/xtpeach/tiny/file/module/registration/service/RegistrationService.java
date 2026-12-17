package com.xtpeach.tiny.file.module.registration.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigLoader;
import com.xtpeach.tiny.file.module.registration.model.request.RegisterUserRequest;
import com.xtpeach.tiny.file.module.registration.model.result.RegisterUserResult;
import com.xtpeach.tiny.file.module.user.mapper.UserMapper;
import com.xtpeach.tiny.file.module.user.model.entity.User;
import com.xtpeach.tiny.file.module.user.service.PasswordPolicyService;
import com.xtpeach.tiny.file.module.user.service.UserAccountIdentifierService;
import com.xtpeach.tiny.file.module.user.service.UserLicensePolicy;
import com.xtpeach.tiny.file.module.user.service.UserRootDirectoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 用户自主注册服务。
 */
@Service
public class RegistrationService {

    @Resource
    private SystemConfigLoader systemConfigLoader;

    @Resource
    private RegistrationConfigService registrationConfigService;

    @Resource
    private RegistrationEmailCodeService registrationEmailCodeService;

    @Resource
    private RegistrationTransactionService registrationTransactionService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordPolicyService passwordPolicyService;

    @Resource
    private UserAccountIdentifierService userAccountIdentifierService;

    @Resource
    private UserRootDirectoryService userRootDirectoryService;

    @Resource
    private UserLicensePolicy userLicensePolicy;

    /**
     * 校验注册请求并创建用户，注册事务提交后创建用户目录。
     *
     * @param   request
     *          注册请求
     * @param   requestIp
     *          请求 IP
     * @return  注册结果，含用户目录创建失败的存储源
     */
    public RegisterUserResult register(RegisterUserRequest request, String requestIp) {
        SystemConfigDTO config = systemConfigLoader.loadSystemConfig();
        registrationConfigService.requireRegistrationAvailable(config, request.getEntry());
        String username = request.getUsername().trim();
        String email = userAccountIdentifierService.normalizeEmail(request.getEmail());
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BizException(ErrorCode.BIZ_PASSWORD_NOT_SAME);
        }
        if (userMapper.countByUsername(username, null) > 0) {
            throw new BizException(ErrorCode.BIZ_REGISTRATION_USERNAME_EXIST);
        }
        userAccountIdentifierService.validateAvailable(username, email, null);
        userLicensePolicy.checkCanCreateUser();
        EmailCodeEngine.VerifiedCode verifiedCode = null;
        if (Boolean.TRUE.equals(config.getRegistrationEmailVerificationEnabled())) {
            if (StringUtils.isBlank(email) || StringUtils.isBlank(request.getEmailCode())) {
                throw new BizException(ErrorCode.BIZ_REGISTRATION_EMAIL_REQUIRED);
            }
            verifiedCode = registrationEmailCodeService.verify(email, request.getEmailCode().trim());
        }
        PasswordPolicyService.PreparedPassword prepared = passwordPolicyService.prepare(new User(), request.getPassword());
        RegisterUserResult result = registrationTransactionService.register(request, requestIp, verifiedCode, prepared);
        result.setRootDirectoryFailures(userRootDirectoryService.initializeTemplateRootDirectories(result.getUserId()));
        return result;
    }

}