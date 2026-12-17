package com.xtpeach.tiny.file.module.storage.service.impl;

import com.xtpeach.tiny.file.module.storage.model.enums.StorageTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.param.HuaweiParam;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractS3BaseFileService;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;

/**
 * @author zhaojun
 */
@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class HuaweiServiceImpl extends AbstractS3BaseFileService<HuaweiParam> {

    @Override
    public void init() {
        initS3Clients(Region.of("obs"), false);
        setUploadCors();
    }

    @Override
    public StorageTypeEnum getStorageTypeEnum() {
        return StorageTypeEnum.HUAWEI;
    }

}