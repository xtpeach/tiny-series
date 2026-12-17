package com.xtpeach.tiny.file.module.config.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.model.result.FrontSiteConfigResult;

/**
 * 站点设置读写时按当前请求调整配置项，用于只对部分请求开放的设置。
 *
 * @author zhaojun
 */
public interface SiteConfigCustomizer {

    /**
     * 保存站点设置前调整待写入的值，置为 null 的字段保持原值。
     *
     * @param   update
     *          待写入的系统配置
     */
    void beforeSiteSettingUpdate(SystemConfigDTO update);

    /**
     * 校验当前请求是否允许修改仪表盘区块排序。
     */
    default void validateDashboardOrderUpdate() {
        throw new BizException(ErrorCode.BIZ_FORBIDDEN);
    }

    /**
     * 返回前台全局配置前调整结果。
     *
     * @param   result
     *          前台全局配置
     */
    void customizeFrontSiteConfig(FrontSiteConfigResult result);

}