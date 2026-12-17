package com.xtpeach.tiny.file.module.storage.service.impl;

import com.xtpeach.tiny.file.module.storage.model.enums.StorageTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.param.MinIOParam;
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
public class MinIOServiceImpl extends AbstractS3BaseFileService<MinIOParam> {

    @Override
    public void init() {
        initS3Clients(Region.of(param.getRegion()), true);
    }

    @Override
    public StorageTypeEnum getStorageTypeEnum() {
        return StorageTypeEnum.MINIO;
    }

}