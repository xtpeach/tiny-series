package com.xtpeach.tiny.file.module.storage.chain.command;

import com.xtpeach.tiny.file.core.exception.biz.StorageSourceFileForbiddenAccessBizException;
import com.xtpeach.tiny.file.module.filter.service.FilterConfigService;
import com.xtpeach.tiny.file.module.storage.chain.FileContext;
import com.xtpeach.tiny.file.module.storage.model.request.base.FileListRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


/**
 * 检查请求的目录是否有访问权限。
 *
 * @author zhaojun
 */
@Service
@RequiredArgsConstructor
public class FileAccessPermissionVerifyCommand {

    private final FilterConfigService filterConfigService;

    /**
     * 校验是否有权限访问此目录
     *
     * @param   context
     *          文件列表规则处理上下文
     */
    public void execute(FileContext context) {
        Integer storageId = context.getStorageId();
        FileListRequest fileListRequest = context.getFileListRequest();

        boolean isInaccessible = filterConfigService.checkFileIsInaccessible(storageId, fileListRequest.getPath());

        if (isInaccessible) {
            throw new StorageSourceFileForbiddenAccessBizException(storageId, fileListRequest.getPath());
        }
    }

}