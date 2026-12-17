package com.xtpeach.tiny.file.module.install.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.SystemException;
import com.xtpeach.tiny.file.core.util.ClientIpUtils;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.install.model.request.InstallSystemRequest;
import com.xtpeach.tiny.file.module.user.service.PasswordPolicyService;
import com.xtpeach.tiny.file.module.user.service.UserCommandService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstallCommandService {

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private UserCommandService userCommandService;

    /**
     * 在同一事务内写入管理员账号和站点配置，客户端 IP 识别写入推荐配置。升级不经过安装流程，已有站点保留原配置。
     * 两个安装请求并发时，后提交的一方因管理员密码已变化被 {@link PasswordPolicyService#apply} 拒绝。
     *
     * @param   installSystemRequest
     *          系统初始化请求
     *
     * @param   prepared
     *          事务外准备的管理员密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void install(InstallSystemRequest installSystemRequest, PasswordPolicyService.PreparedPassword prepared) {
        boolean updateFlag = userCommandService.initAdminUser(installSystemRequest.getUsername(), prepared);
        if (!updateFlag) {
            throw new SystemException(ErrorCode.BIZ_SYSTEM_INIT_ERROR);
        }

        SystemConfigDTO systemConfigDTO = new SystemConfigDTO();
        systemConfigDTO.setSiteName(installSystemRequest.getSiteName());
        systemConfigDTO.setCustomClientIpHeaders(ClientIpUtils.RECOMMENDED_HEADERS);
        systemConfigDTO.setTrustedProxyCidrs(ClientIpUtils.RECOMMENDED_TRUSTED_PROXY_CIDRS);
        systemConfigDTO.setInstalled(true);
        systemConfigService.updateSystemConfig(systemConfigDTO);
    }

}