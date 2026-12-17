package com.xtpeach.tiny.file.module.permission.service;

import com.xtpeach.tiny.file.module.permission.model.result.SimplePermissionItemResult;
import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;

/**
 * 补充返回给权限选择界面的权限项信息。
 *
 * @author zhaojun
 */
public interface PermissionItemCustomizer {

    /**
     * 补充权限项。
     *
     * @param   operatorType
     *          权限枚举
     * @param   item
     *          已填充名称、说明与依赖的权限项
     */
    void customize(FileOperatorTypeEnum operatorType, SimplePermissionItemResult item);

}