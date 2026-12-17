package com.xtpeach.tiny.file.module.share.service;

import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.log.model.enums.AuditLogActionEnum;
import com.xtpeach.tiny.file.module.log.service.AuditLogService;
import com.xtpeach.tiny.file.module.log.util.AuditValueFormatter;
import com.xtpeach.tiny.file.module.share.model.request.CreateShareLinkRequest;
import com.xtpeach.tiny.file.module.share.model.result.CreateShareLinkResult;
import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;
import com.xtpeach.tiny.file.module.storage.service.StoragePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShareCreationService {

    private final StoragePermissionService storagePermissionService;

    private final ShareLinkService shareLinkService;

    private final AuditLogService auditLogService;

    public CreateShareLinkResult createShareLink(CreateShareLinkRequest request) {
        storagePermissionService.check(request.getStorageKey(), FileOperatorTypeEnum.SHARE_LINK);
        Map<String, Object> detail = AuditValueFormatter.detail("storageKey", request.getStorageKey(),
                "shareType", request.getShareType(),
                "entryCount", request.getShareEntries().size(),
                "expireTime", request.getExpireDate(),
                "customKeyUsed", StringUtils.isNotBlank(request.getShareKey()));
        try {
            CreateShareLinkResult result = shareLinkService.createShareLink(request);
            auditLogService.success(AuditLogActionEnum.SHARE_CREATE, "SHARE", result.getShareKey(), result.getShareKey(),
                    "创建分享链接", AuditValueFormatter.detailWithMessage(detail, null, "shareKey", result.getShareKey()));
            return result;
        } catch (Exception e) {
            auditLogService.fail(AuditLogActionEnum.SHARE_CREATE, "SHARE", request.getShareKey(), request.getShareKey(),
                    "创建分享链接失败", AuditValueFormatter.detailWithMessage(detail, e.getMessage(), "shareKey", request.getShareKey()));
            throw e;
        }
    }

}