package com.xtpeach.tiny.file.module.storage.service.query;

import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.FileUtils;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.log.model.enums.AuditLogSceneEnum;
import com.xtpeach.tiny.file.module.password.model.dto.VerifyResultDTO;
import com.xtpeach.tiny.file.module.password.service.PasswordConfigService;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseItemAppRequest;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseSceneResolved;
import org.springframework.stereotype.Service;

/**
 * 单文件访问校验服务。
 *
 * @author zhaojun
 */
@Service
public class FileItemAccessService {

    private final PasswordConfigService passwordConfigService;

    public FileItemAccessService(PasswordConfigService passwordConfigService) {
        this.passwordConfigService = passwordConfigService;
    }

    /**
     * 校验单文件查询的父目录密码。
     *
     * @param   resolved
     *          浏览场景解析结果
     *
     * @param   request
     *          单文件查询请求
     */
    public void verifyParentFolderPassword(BrowseSceneResolved resolved, BrowseItemAppRequest request) {
        if (!request.isVerifyParentFolderPassword()) {
            return;
        }

        String parentPath = FileUtils.getParentPath(request.getPath());
        String fullPath = StringUtils.concat(resolved.getFileService().getCurrentUserBasePath(), parentPath);
        VerifyResultDTO verifyResultDTO = passwordConfigService.verifyPassword(resolved.getStorageId(),
                fullPath,
                request.getFolderPassword());
        if (!verifyResultDTO.isPassed()) {
            String name = FileUtils.getName(request.getPath());
            passwordConfigService.recordVerifyFail(resolved.getStorageKey(), parentPath, name,
                    resolveAuditScene(resolved), name, verifyResultDTO);
            throw new BizException(verifyResultDTO.getErrorCode());
        }
    }

    private String resolveAuditScene(BrowseSceneResolved resolved) {
        if (resolved.getSceneType() == null) {
            return AuditLogSceneEnum.FILE_ITEM.getValue();
        }
        return resolved.getSceneType().name();
    }

}