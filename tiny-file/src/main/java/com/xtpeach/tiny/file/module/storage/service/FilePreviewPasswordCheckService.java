package com.xtpeach.tiny.file.module.storage.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.FileUtils;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.password.model.dto.VerifyResultDTO;
import com.xtpeach.tiny.file.module.password.service.PasswordConfigService;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import com.xtpeach.tiny.file.module.storage.service.query.StorageSourceResolver;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 文件预览密码校验服务。
 *
 * @author zhaojun
 */
@Slf4j
@Service
public class FilePreviewPasswordCheckService {

    @Resource
    private PasswordConfigService passwordConfigService;

    @Resource
    private StorageSourceResolver storageSourceResolver;

    /**
     * 按文件父目录校验预览密码。
     *
     * @param   storageKey
     *          存储源 key
     *
     * @param   filePath
     *          文件路径
     *
     * @param   password
     *          输入密码
     */
    public void verifyPreviewFileAccess(String storageKey, String filePath, String password) {
        AbstractBaseFileService<?> fileService = storageSourceResolver.getByStorageKey(storageKey);
        if (fileService == null) {
            throw new BizException(ErrorCode.BIZ_STORAGE_NOT_FOUND);
        }

        String parentPath = FileUtils.getParentPath(filePath);
        String fullPath = StringUtils.concat(fileService.getCurrentUserBasePath(), parentPath);
        if (log.isDebugEnabled()) {
            log.debug("校验文件预览目录密码, storageId: {}, filePath: {}, parentPath: {}",
                    fileService.getStorageId(),
                    filePath,
                    fullPath);
        }
        VerifyResultDTO verifyResultDTO = passwordConfigService.verifyPassword(fileService.getStorageId(), fullPath, password);
        if (!verifyResultDTO.isPassed()) {
            throw new BizException(verifyResultDTO.getErrorCode());
        }
    }

}