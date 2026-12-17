package com.xtpeach.tiny.file.module.config.service;

import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.model.result.FrontSiteConfigResult;
import com.xtpeach.tiny.file.module.storage.service.StorageSourceLicensePolicy;
import com.xtpeach.tiny.file.module.user.service.UserLicensePolicy;
import org.springframework.stereotype.Component;

/**
 * 站点设置默认实现，没有其他 {@link SiteConfigCustomizer} 时生效，下发开源版默认资源上限。
 *
 * @author zhaojun
 */
@Component
public class DefaultSiteConfigCustomizer implements SiteConfigCustomizer {

    @Override
    public void beforeSiteSettingUpdate(SystemConfigDTO update) {
    }

    @Override
    public void customizeFrontSiteConfig(FrontSiteConfigResult result) {
        result.setLicenseMaxUsers(UserLicensePolicy.FREE_MAX_USERS);
        result.setLicenseMaxStorages(StorageSourceLicensePolicy.FREE_MAX_STORAGES);
    }

}