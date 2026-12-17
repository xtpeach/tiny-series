package com.xtpeach.tiny.file.module.storage.extension;

import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import org.springframework.stereotype.Component;

/**
 * 不校验目录内容的默认实现，没有其他 {@link FolderOperationGuard} 时生效。
 *
 * @author zhaojun
 */
@Component
public class NoopFolderOperationGuard implements FolderOperationGuard {

    @Override
    public void check(AbstractBaseFileService<?> fileService, String sourcePath, String targetPath,
                      FileOperatorTypeEnum operation) {
    }

}