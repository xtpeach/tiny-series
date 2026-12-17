package com.xtpeach.tiny.file.module.share.service;

import cn.hutool.core.util.StrUtil;
import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.exception.core.SystemException;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.core.util.LocalProxyDownloadUtils;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.log.model.enums.AuditLogSceneEnum;
import com.xtpeach.tiny.file.module.share.context.ShareAccessContext;
import com.xtpeach.tiny.file.module.share.model.entity.ShareLink;
import com.xtpeach.tiny.file.module.share.model.result.ShareFileInfoResult;
import com.xtpeach.tiny.file.module.share.model.result.ShareLinkResult;
import com.xtpeach.tiny.file.module.share.util.ShareLinkFormatUtils;
import com.xtpeach.tiny.file.module.storage.extension.FileAccessRules;
import com.xtpeach.tiny.file.module.storage.extension.ThumbnailUrlIssuer;
import com.xtpeach.tiny.file.module.storage.model.enums.FileTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import com.xtpeach.tiny.file.module.storage.service.query.FileQueryAppService;
import com.xtpeach.tiny.file.module.storage.service.query.StorageSourceResolver;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseItemAppRequest;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseItemCoreResult;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseListAppRequest;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseListCoreResult;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseSceneTypeEnum;
import com.xtpeach.tiny.file.module.password.service.PasswordConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 分享文件操作服务
 * 处理分享链接下的文件列表、下载地址和文件项查询。
 *
 * @author zhaojun
 */
@Slf4j
@Service
public class ShareLinkFileService {

    @Resource
    private ShareLinkService shareLinkService;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private FileQueryAppService fileQueryAppService;

    @Resource
    private StorageSourceResolver storageSourceResolver;

    @Resource
    private ShareEntryScopeValidator shareEntryScopeValidator;

    @Resource
    private ShareDownloadSignService shareDownloadSignService;

    @Resource
    private FileAccessRules fileAccessRules;

    @Resource
    private ThumbnailUrlIssuer thumbnailUrlIssuer;

    /**
     * 获取分享文件列表
     *
     * @param shareKey     分享链接 key
     * @param relativePath 相对路径
     * @param password     分享密码
     * @param folderPassword 目录密码
     * @param orderBy      排序字段
     * @param orderDirection 排序方向
     * @return 分享文件信息
     */
    public ShareFileInfoResult getShareFileList(String shareKey, String relativePath, String password, String folderPassword, String orderBy, String orderDirection) {
        ShareLink shareLink = shareLinkService.getPasswordVerifiedShareLink(
                shareKey, password, relativePath, AuditLogSceneEnum.FILE_LIST);

        try {
            BrowseListCoreResult browseListCoreResult = fileQueryAppService.list(BrowseListAppRequest.builder()
                    .sceneType(BrowseSceneTypeEnum.SHARE)
                    .storageKey(shareLink.getStorageKey())
                    .path(relativePath)
                    .folderPassword(folderPassword)
                    .orderBy(orderBy)
                    .orderDirection(orderDirection)
                    .shareKey(shareKey)
                    .shareBasePath(shareLink.getSharePath())
                    .shareUserId(shareLink.getUserId())
                    .shareItem(shareLink.getShareItem())
                    .ignoreFolderPassword(Boolean.TRUE.equals(shareLink.getIgnoreFolderPassword()))
                    .build());

            ShareLinkResult shareLinkResult = shareLinkService.buildVisitorShareInfo(shareLink);

            // 更新访问次数（只在访问根路径时更新）
            if (StrUtil.isBlank(relativePath) || "/".equals(relativePath)) {
                shareLinkService.incrementAccessCount(shareKey);
            }

            ShareFileInfoResult shareFileInfoResult = new ShareFileInfoResult(
                    browseListCoreResult.getFiles(),
                    browseListCoreResult.getPath(),
                    browseListCoreResult.getPasswordPattern(),
                    shareLinkResult);
            boolean allowsFileContent = SharePermissionService.allowsFileContent(shareLink);
            browseListCoreResult.getFiles().forEach(file -> {
                if (!allowsFileContent) {
                    file.setUrl(null);
                    file.setDownloadUrl(null);
                    return;
                }
                if (file.getType() != FileTypeEnum.FILE) {
                    return;
                }
                String filePath = StringUtils.concat(relativePath, file.getName());
                String downloadUrl = ShareLinkFormatUtils.buildDownloadPath(shareKey, filePath,
                        shareDownloadSignService.generate(shareKey, filePath));
                file.setDownloadUrl(Boolean.TRUE.equals(shareLink.getAllowDownload())
                        ? LocalProxyDownloadUtils.buildAttachmentUrl(downloadUrl, file.getUrl(),
                                systemConfigService.getAxiosFromDomainOrSetting()) : null);
                file.setUrl(downloadUrl);
            });
            thumbnailUrlIssuer.issueForShare(browseListCoreResult.getFiles(), shareLink, relativePath);
            shareFileInfoResult.setPermission(SharePermissionService.toPermissionMap(shareLink));
            return shareFileInfoResult;

        } catch (BizException | SystemException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ErrorCode.BIZ_SHARE_FILE_LIST_ERROR, ErrorCode.BIZ_SHARE_FILE_LIST_ERROR.getMessage() + ": " + e.getMessage(), e);
        }
    }

    /**
     * 获取分享文件的下载地址
     *
     * @param shareKey 分享链接 key
     * @param filePath 文件路径
     * @param sign 下载签名
     * @param download 是否显式请求附件下载
     * @return 下载地址
     */
    public String getShareFileDownloadUrl(String shareKey, String filePath, String sign, boolean download) {
        if (!shareDownloadSignService.validate(shareKey, filePath, sign)) {
            throw new BizException(ErrorCode.BIZ_INVALID_SIGNATURE);
        }
        ShareLink shareLink = shareLinkService.getValidShareLink(shareKey);
        // 签名有效期内管理员可能已收回预览和下载权限，下载时按当前分享权限再次校验。
        if (!SharePermissionService.allowsFileContent(shareLink)
                || (download && !Boolean.TRUE.equals(shareLink.getAllowDownload()))) {
            throw new BizException(ErrorCode.BIZ_SHARE_CONTENT_FORBIDDEN);
        }

        try {
            shareEntryScopeValidator.validatePath(shareLink.getShareItem(), filePath);
            AbstractBaseFileService<?> fileService = storageSourceResolver.getByStorageKey(shareLink.getStorageKey());
            if (fileService == null) {
                throw new BizException(ErrorCode.BIZ_STORAGE_NOT_FOUND);
            }
            String fullPath = StringUtils.concat(shareLink.getSharePath(), filePath);
            fileAccessRules.requireOperationAllowed(
                    shareLink.getUserId(), fileService.getStorageId(), fullPath, FileTypeEnum.FILE);
            ShareAccessContext.setShareAccess(shareKey, shareLink.getSharePath(), shareLink.getUserId(),
                    Boolean.TRUE.equals(shareLink.getIgnoreFolderPassword()));
            try {
                shareLinkService.incrementDownloadCount(shareKey);

                return fileService.getDownloadUrl(fullPath);
            } catch (BizException e) {
                throw new BizException(e, ErrorCode.BIZ_SHARE_FILE_DOWNLOAD_ERROR.getMessage() + ": " + e.getMessage());
            } catch (SystemException e) {
                throw e;
            } catch (Exception e) {
                throw new BizException(ErrorCode.BIZ_SHARE_FILE_DOWNLOAD_ERROR, ErrorCode.BIZ_SHARE_FILE_DOWNLOAD_ERROR.getMessage() + ": " + e.getMessage(), e);
            }
        } finally {
            ShareAccessContext.clear();
        }
    }

    /**
     * 获取分享文件项信息。
     *
     * @param   shareLink
     *          分享链接
     *
     * @param   filePath
     *          文件路径
     *
     * @param   folderPassword
     *          目录密码
     *
     * @return  文件项信息
     */
    public FileItemResult getShareFileItem(ShareLink shareLink, String filePath, String folderPassword) {

        try {
            BrowseItemCoreResult browseItemCoreResult = fileQueryAppService.getItem(BrowseItemAppRequest.builder()
                    .sceneType(BrowseSceneTypeEnum.SHARE)
                    .storageKey(shareLink.getStorageKey())
                    .path(filePath)
                    .folderPassword(folderPassword)
                    .verifyParentFolderPassword(true)
                    .shareKey(shareLink.getShareKey())
                    .shareBasePath(shareLink.getSharePath())
                    .shareUserId(shareLink.getUserId())
                    .shareItem(shareLink.getShareItem())
                    .ignoreFolderPassword(Boolean.TRUE.equals(shareLink.getIgnoreFolderPassword()))
                    .build());
            return browseItemCoreResult.getFileItem();
        } catch (BizException | SystemException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ErrorCode.BIZ_SHARE_FILE_INFO_ERROR, ErrorCode.BIZ_SHARE_FILE_INFO_ERROR.getMessage() + ": " + e.getMessage(), e);
        }
    }

    /**
     * 校验访客、分享密码和预览权限后获取分享链接。
     *
     * @param   shareKey
     *          分享链接 key
     *
     * @param   password
     *          分享密码
     *
     * @return  分享链接
     */
    public ShareLink getPreviewableShareLink(String shareKey, String password) {
        ShareLink shareLink = shareLinkService.getPasswordVerifiedShareLink(
                shareKey, password, null, AuditLogSceneEnum.VALIDATE);
        if (!Boolean.TRUE.equals(shareLink.getAllowPreview())) {
            throw new BizException(ErrorCode.BIZ_SHARE_PREVIEW_FORBIDDEN);
        }
        return shareLink;
    }

}