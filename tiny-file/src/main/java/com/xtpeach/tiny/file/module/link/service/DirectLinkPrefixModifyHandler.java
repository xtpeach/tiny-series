package com.xtpeach.tiny.file.module.link.service;

import com.xtpeach.tiny.file.core.config.spring.DynamicRequestMappingRegistry;
import com.xtpeach.tiny.file.module.config.event.ISystemConfigRuntimeModifyHandler;
import com.xtpeach.tiny.file.module.config.event.SystemConfigChange;
import com.xtpeach.tiny.file.module.config.model.entity.SystemConfig;
import com.xtpeach.tiny.file.module.link.controller.DirectLinkController;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

/**
 * 接收系统设置修改事件, 修改直链前缀时, 动态更新直链前缀.
 *
 * @author zhaojun
 */
@Slf4j
@Component
public class DirectLinkPrefixModifyHandler implements ISystemConfigRuntimeModifyHandler {

    @Resource
    private DynamicRequestMappingRegistry dynamicRequestMappingRegistry;

    @Override
    public void modify(SystemConfigChange systemConfigChange) {
        String oldValue = systemConfigChange.originalSystemConfig().getValue();
        String newValue = systemConfigChange.newSystemConfig().getValue();
        RequestMappingInfo requestMappingInfo = RequestMappingInfo.paths(newValue + DirectLinkController.DIRECT_LINK_SUFFIX_PATH).build();
        dynamicRequestMappingRegistry.update(SystemConfig.DIRECT_LINK_PREFIX_NAME, requestMappingInfo);
        log.info("检测到修改了直链前缀, [{}] -> [{}], 已自动更新直链前缀.", oldValue, newValue);
    }

    @Override
    public boolean matches(String name) {
        return SystemConfig.DIRECT_LINK_PREFIX_NAME.equals(name);
    }

}