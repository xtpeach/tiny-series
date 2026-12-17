package com.xtpeach.tiny.file.module.storage.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.biz.StorageSourceIllegalOperationBizException;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.onlyoffice.context.OnlyOfficeCallbackContext;
import com.xtpeach.tiny.file.module.storage.extension.FileAccessRules;
import com.xtpeach.tiny.file.module.user.util.ZFileAuthUtil;
import com.xtpeach.tiny.file.module.storage.context.StorageContextFlag;
import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.enums.FileTypeEnum;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import com.xtpeach.tiny.file.module.user.service.UserStorageSourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 当前用户的存储源操作权限校验。
 *
 * @author zhaojun
 */
@Service
public class StoragePermissionService {

    @Resource
    private StorageSourceService storageSourceService;

    @Resource
    private UserStorageSourceService userStorageSourceService;

    @Resource
    private FileAccessRules fileAccessRules;

    /**
     * 根据存储源 key 校验当前用户的文件操作权限。
     *
     * @param   storageKey
     *          存储源 key
     * @param   action
     *          文件操作类型
     * @return  存储源 ID
     */
    public Integer check(String storageKey, FileOperatorTypeEnum action) {
        Integer storageId = storageSourceService.findIdByKey(storageKey);
        if (storageId == null) {
            throw new BizException(ErrorCode.BIZ_STORAGE_NOT_FOUND);
        }
        check(storageId, action);
        return storageId;
    }

    /**
     * 根据存储源 ID 校验当前用户的文件操作权限。
     *
     * @param   storageId
     *          存储源 ID
     * @param   action
     *          文件操作类型
     */
    public void check(Integer storageId, FileOperatorTypeEnum action) {
        if (StorageContextFlag.CONNECTION_PROBE.isActive() || StorageContextFlag.ROOT_BROWSE.isActive()) {
            return;
        }

        if (!userStorageSourceService.checkCurrentUserPermission(storageId, action)) {
            throw new StorageSourceIllegalOperationBizException(storageId, action.getValue(), action.getName());
        }
    }

    /**
     * 根据存储源服务校验当前用户的文件操作权限。
     *
     * @param   fileService
     *          存储源服务
     * @param   action
     *          文件操作类型
     */
    public void check(AbstractBaseFileService<?> fileService, FileOperatorTypeEnum action) {
        check(fileService.getStorageId(), action);
    }

    public void checkFilePath(Integer storageId, String fullPath, FileTypeEnum fileType) {
        fileAccessRules.requireOperationAllowed(
                currentOperatorUserId(), storageId, fullPath, fileType);
    }

    /**
     * 当前操作人：OnlyOffice 回调中为回调上下文记录的用户，其余为当前登录用户。
     *
     * @return  用户 ID
     */
    public Integer currentOperatorUserId() {
        return OnlyOfficeCallbackContext.isCallbackContext()
                ? OnlyOfficeCallbackContext.getUserId() : ZFileAuthUtil.getCurrentUserId();
    }

}