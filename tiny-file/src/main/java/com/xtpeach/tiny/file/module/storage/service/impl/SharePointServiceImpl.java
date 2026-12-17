package com.xtpeach.tiny.file.module.storage.service.impl;

import com.xtpeach.tiny.file.module.storage.model.enums.MicrosoftCloudEnum;
import com.xtpeach.tiny.file.module.storage.model.enums.StorageTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.param.SharePointParam;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractSharePointServiceBase;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

/**
 * @author zhaojun
 */
@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SharePointServiceImpl extends AbstractSharePointServiceBase<SharePointParam> {

    @Override
    public StorageTypeEnum getStorageTypeEnum() {
        return StorageTypeEnum.SHAREPOINT_DRIVE;
    }

    @Override
    protected MicrosoftCloudEnum getCloud() {
        return MicrosoftCloudEnum.GLOBAL;
    }

}