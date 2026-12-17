package com.xtpeach.tiny.file.module.install.controller;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.xtpeach.tiny.file.core.annotation.DemoDisable;
import com.xtpeach.tiny.file.core.util.AjaxJson;
import com.xtpeach.tiny.file.module.install.model.request.InstallSystemRequest;
import com.xtpeach.tiny.file.module.install.service.InstallService;
import com.xtpeach.tiny.file.module.user.service.login.PasswordTransferCryptoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 系统初始化接口
 *
 * @author zhaojun
 */
@Tag(name = "初始化模块")
@RestController
@RequestMapping("/api")
public class InstallController {

    @Resource
    private InstallService installService;

    @Resource
    private PasswordTransferCryptoService passwordTransferCryptoService;

    @GetMapping("/install/status")
    @ApiOperationSupport(order = 1)
    @Operation(summary = "获取系统初始化状态", description = "读取系统配置中的已初始化标记, 已初始化返回 true, 未初始化返回 false")
    public AjaxJson<Boolean> isInstall() {
        return AjaxJson.getSuccessData(installService.getSystemIsInstalled());
    }

    @ApiOperationSupport(order = 2)
    @Operation(summary = "初始化系统", description = "设置管理员用户名、密码和站点名称并标记系统已初始化, 系统已初始化时返回错误")
    @PostMapping("/install")
    @DemoDisable
    public AjaxJson<Void> install(@RequestBody InstallSystemRequest installSystemRequest) {
        installSystemRequest.setPassword(passwordTransferCryptoService.decryptIfEncrypted(installSystemRequest.getPassword()));
        installService.install(installSystemRequest);
        return AjaxJson.getSuccess();
    }

}