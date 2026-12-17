package com.xtpeach.tiny.file.module.storage.model.param;

import com.xtpeach.tiny.file.module.storage.annotation.StorageParamItem;
import lombok.Getter;
import lombok.Setter;

/**
 * @author zhaojun
 */
@Getter
@Setter
public class DogeCloudParam extends S3BaseParam {

    @StorageParamItem(group = StorageParamItem.GROUP_CONNECTION, ignoreInput = true)
    private String endPoint;

    @StorageParamItem(group = StorageParamItem.GROUP_CONNECTION, ignoreInput = true)
    private String endPointScheme;

    @StorageParamItem(group = StorageParamItem.GROUP_CONNECTION, ignoreInput = true)
    private String bucketName;

    @StorageParamItem(name = "存储空间名称", group = StorageParamItem.GROUP_CONNECTION, order = 40)
    private String originBucketName;

    @StorageParamItem(group = StorageParamItem.GROUP_ADVANCED, ignoreInput = true)
    private boolean isPrivate;

    @StorageParamItem(group = StorageParamItem.GROUP_ADVANCED, ignoreInput = true)
    private Integer tokenTime;

}