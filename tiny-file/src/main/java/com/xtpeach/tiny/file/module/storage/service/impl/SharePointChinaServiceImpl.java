package com.xtpeach.tiny.file.module.storage.service.impl;

import com.xtpeach.tiny.file.module.storage.model.enums.MicrosoftCloudEnum;
import com.xtpeach.tiny.file.module.storage.model.enums.StorageTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.param.SharePointChinaParam;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractSharePointServiceBase;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

/**
 * @author zhaojun
 */
@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SharePointChinaServiceImpl extends AbstractSharePointServiceBase<SharePointChinaParam> {

    @Override
    public StorageTypeEnum getStorageTypeEnum() {
        return StorageTypeEnum.SHAREPOINT_DRIVE_CHINA;
    }

    @Override
    protected MicrosoftCloudEnum getCloud() {
        return MicrosoftCloudEnum.CHINA;
    }

}