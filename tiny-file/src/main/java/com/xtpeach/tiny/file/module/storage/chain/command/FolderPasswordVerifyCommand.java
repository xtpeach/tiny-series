package com.xtpeach.tiny.file.module.storage.chain.command;

import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.log.model.enums.AuditLogSceneEnum;
import com.xtpeach.tiny.file.module.password.model.dto.VerifyResultDTO;
import com.xtpeach.tiny.file.module.user.service.UserStorageSourceService;
import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;
import com.xtpeach.tiny.file.module.password.service.PasswordConfigService;
import com.xtpeach.tiny.file.module.storage.chain.FileContext;
import com.xtpeach.tiny.file.module.storage.model.request.base.FileListRequest;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


/**
 * 校验当前请求的文件夹是否需要密码校验，密码不正确时抛出异常。
 *
 * @author zhaojun
 */
@Service
@RequiredArgsConstructor
public class FolderPasswordVerifyCommand {

    private final PasswordConfigService passwordConfigService;

    private final UserStorageSourceService userStorageSourceService;

    /**
     * 校验当前文件是否需要密码.
     *
     * @param   context
     *          文件列表规则处理上下文
     */
    public void execute(FileContext context) {
        Integer storageId = context.getStorageId();

        FileListRequest fileListRequest = context.getFileListRequest();
        String path = fileListRequest.getPath();
        String password = fileListRequest.getPassword();

        AbstractBaseFileService<?> fileService = context.getFileService();
        String fullPath = StringUtils.concat(fileService.getCurrentUserBasePath(), path);

        // 分享模式下，如果分享者拥有忽略密码权限，则跳过目录密码校验
        Integer operatorUserId = context.getOperatorUserId();
        if (operatorUserId != null) {
            boolean ignorePwd = userStorageSourceService.hasUserStorageOperatorPermission(operatorUserId, storageId, FileOperatorTypeEnum.IGNORE_PASSWORD);
            if (ignorePwd) {
                return;
            }
        }

        VerifyResultDTO verifyResultDTO = passwordConfigService.verifyPassword(storageId, fullPath, password);
        if (!verifyResultDTO.isPassed()) {
            passwordConfigService.recordVerifyFail(fileListRequest.getStorageKey(), path, null,
                    AuditLogSceneEnum.FILE_LIST.getValue(), path, verifyResultDTO);
            throw new BizException(verifyResultDTO.getErrorCode());
        }

        context.setPasswordPattern(verifyResultDTO.getPattern());
    }

}