package com.xtpeach.tiny.file.module.share.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.node.ObjectNode;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.annotation.DemoDisable;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.exception.core.SystemException;
import com.xtpeach.tiny.file.core.util.AjaxJson;
import com.xtpeach.tiny.file.module.share.service.ShareCreationService;
import com.xtpeach.tiny.file.core.util.LocalProxyDownloadUtils;
import com.xtpeach.tiny.file.core.util.RequestHolder;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.user.util.ZFileAuthUtil;
import com.xtpeach.tiny.file.core.util.ExcelExportUtils;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.onlyoffice.model.OnlyOfficeFile;
import com.xtpeach.tiny.file.module.onlyoffice.service.OnlyOfficeConfigService;
import com.xtpeach.tiny.file.module.onlyoffice.service.OnlyOfficePreviewAvailabilityService;
import com.xtpeach.tiny.file.module.share.context.ShareAccessContext;
import com.xtpeach.tiny.file.module.share.model.entity.ShareLink;
import com.xtpeach.tiny.file.module.share.model.request.CreateShareLinkRequest;
import com.xtpeach.tiny.file.module.share.model.request.ShareFileListRequest;
import com.xtpeach.tiny.file.module.share.model.request.ShareFilePreviewRequest;
import com.xtpeach.tiny.file.module.share.model.request.ShareLinkListRequest;
import com.xtpeach.tiny.file.module.share.model.request.ShareOnlyOfficeConfigTokenRequest;
import com.xtpeach.tiny.file.module.share.model.request.VerifySharePasswordRequest;
import com.xtpeach.tiny.file.module.share.model.result.CreateShareLinkResult;
import com.xtpeach.tiny.file.module.share.model.result.ShareFileInfoResult;
import com.xtpeach.tiny.file.module.share.model.result.ShareAccessResult;
import com.xtpeach.tiny.file.module.share.model.result.ShareLinkResult;
import com.xtpeach.tiny.file.module.share.service.ShareLinkFileService;
import com.xtpeach.tiny.file.module.share.service.ShareLinkService;
import com.xtpeach.tiny.file.module.share.service.ShareDownloadSignService;
import com.xtpeach.tiny.file.module.share.util.ShareLinkFormatUtils;
import com.xtpeach.tiny.file.module.storage.model.enums.FileTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 分享文件相关接口
 *
 * @author zhaojun
 */
@Tag(name = "分享文件模块")
@ApiSort(3)
@Slf4j
@RequestMapping("/api/share")
@RestController
@RequiredArgsConstructor
public class ShareLinkController {

    private final ShareCreationService operations;

    @Resource
    private ShareLinkService shareLinkService;

    @Resource
    private ShareLinkFileService shareLinkFileService;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private OnlyOfficeConfigService onlyOfficeConfigService;

    @Resource
    private OnlyOfficePreviewAvailabilityService onlyOfficePreviewAvailabilityService;

    @Resource
    private ShareDownloadSignService shareDownloadSignService;

    @ApiOperationSupport(order = 1)
    @Operation(summary = "创建分享链接", description = "根据指定的文件或文件夹创建分享链接")
    @PostMapping("/create")
    public AjaxJson<CreateShareLinkResult> createShareLink(@Valid @RequestBody CreateShareLinkRequest request) {
        return AjaxJson.getSuccessData(operations.createShareLink(request));
    }

    @ApiOperationSupport(order = 2)
    @Operation(summary = "获取分享信息", description = "加密分享仅返回分享码和密码提示，公开分享返回详情")
    @GetMapping("/info/{shareKey}")
    @Parameter(in = ParameterIn.PATH, name = "shareKey", description = "分享链接key", required = true, schema = @Schema(type = "string"))
    public AjaxJson<ShareAccessResult> getShareInfo(@PathVariable String shareKey) {
        return AjaxJson.getSuccessData(shareLinkService.getShareLinkInfo(shareKey));
    }

    @ApiOperationSupport(order = 3)
    @Operation(summary = "验证分享密码", description = "验证分享链接的访问密码")
    @PostMapping("/verify")
    public AjaxJson<Boolean> verifyPassword(@Valid @RequestBody VerifySharePasswordRequest request) {
        boolean isValid = shareLinkService.verifyPassword(request.getShareKey(), request.getPassword());
        return AjaxJson.getSuccessData(isValid);
    }

    @Operation(summary = "验密并获取分享信息", description = "密码正确时返回访客可见的分享详情，密码错误时 data 为空")
    @PostMapping(value = "/verify", params = "includeInfo=true")
    public AjaxJson<ShareLinkResult> getVerifiedShareInfo(@Valid @RequestBody VerifySharePasswordRequest request) {
        return AjaxJson.getSuccessData(shareLinkService.getVerifiedShareInfo(request.getShareKey(), request.getPassword()));
    }

    @ApiOperationSupport(order = 4)
    @Operation(summary = "获取分享文件列表", description = "获取分享链接中的文件和文件夹列表")
    @PostMapping("/files")
    public AjaxJson<ShareFileInfoResult> getShareFileList(@Valid @RequestBody ShareFileListRequest request) {
        request.handleDefaultValue();

        ShareFileInfoResult result = shareLinkFileService.getShareFileList(
                request.getShareKey(),
                request.getPath(),
                request.getPassword(),
                request.getFolderPassword(),
                request.getOrderBy(),
                request.getOrderDirection()
        );

        return AjaxJson.getSuccessData(result);
    }

    @Operation(summary = "获取分享文件预览地址", description = "校验分享访问、预览权限、文件范围和目录密码后签发目标文件地址")
    @PostMapping("/file/preview-url")
    public AjaxJson<String> getShareFilePreviewUrl(@Valid @RequestBody ShareFilePreviewRequest request) {
        String path = StringUtils.concat(request.getPath());
        ShareLink shareLink = shareLinkFileService.getPreviewableShareLink(request.getShareKey(), request.getSharePassword());
        FileItemResult fileInfo = shareLinkFileService.getShareFileItem(shareLink, path, request.getFolderPassword());
        if (fileInfo == null || fileInfo.getType() != FileTypeEnum.FILE) {
            throw new BizException(ErrorCode.BIZ_FILE_NOT_EXIST);
        }
        if (StringUtils.isBlank(fileInfo.getUrl())) {
            throw new BizException(ErrorCode.BIZ_SHARE_CONTENT_FORBIDDEN);
        }
        return AjaxJson.getSuccessData(buildShareDownloadUrl(request.getShareKey(), path));
    }

    /**
     * 获取分享 OnlyOffice 预览配置。
     *
     * @param   request
     *          分享 OnlyOffice 配置请求
     *
     * @return  OnlyOffice 预览配置
     */
    @ApiOperationSupport(order = 5)
    @Operation(summary = "获取分享 OnlyOffice 预览配置", description = "校验分享权限和目录密码后生成 OnlyOffice 预览配置")
    @PostMapping("/onlyOffice/config/token")
    public AjaxJson<ObjectNode> getShareOnlyOfficeConfigToken(@Valid @RequestBody ShareOnlyOfficeConfigTokenRequest request) {
        request.handleDefaultValue();

        ShareLink shareLink = shareLinkFileService.getPreviewableShareLink(request.getShareKey(), request.getSharePassword());
        FileItemResult fileInfo = shareLinkFileService.getShareFileItem(shareLink, request.getPath(), request.getFolderPassword());
        if (fileInfo == null) {
            throw new BizException(ErrorCode.BIZ_FILE_NOT_EXIST);
        }
        onlyOfficePreviewAvailabilityService.verify();
        fileInfo.setUrl(buildShareDownloadUrl(request.getShareKey(), request.getPath()));

        String originalPath = request.getPath();
        String basePath = shareLink.getSharePath();
        String fullPath = StringUtils.concat(basePath, originalPath);
        OnlyOfficeFile onlyOfficeFile = new OnlyOfficeFile(shareLink.getStorageKey(),
                fullPath,
                originalPath,
                basePath,
                shareLink.getUserId());

        try {
            ShareAccessContext.setShareAccess(request.getShareKey(),
                    basePath,
                    shareLink.getUserId(),
                    Boolean.TRUE.equals(shareLink.getIgnoreFolderPassword()));
            // 分享页不允许查看文档历史。
            return AjaxJson.getSuccessData(onlyOfficeConfigService.createConfig(fileInfo,
                    onlyOfficeFile,
                    false,
                    true,
                    false));
        } finally {
            ShareAccessContext.clear();
        }
    }

    private String buildShareDownloadUrl(String shareKey, String path) {
        return StringUtils.trimEndSlashes(systemConfigService.getAxiosFromDomainOrSetting())
                + ShareLinkFormatUtils.buildDownloadPath(shareKey, path, shareDownloadSignService.generate(shareKey, path));
    }

    @ApiOperationSupport(order = 6)
    @Operation(summary = "下载分享文件", description = "通过分享签名访问文件；本站代理内部转发，外部地址返回302；download=true 仅用于本站附件下载")
    @GetMapping("/download/{shareKey}")
    @Parameter(in = ParameterIn.PATH, name = "shareKey", description = "分享链接key", required = true, schema = @Schema(type = "string"))
    @Parameter(in = ParameterIn.QUERY, name = "path", description = "文件路径", required = true, schema = @Schema(type = "string"))
    @Parameter(in = ParameterIn.QUERY, name = "sign", description = "分享下载签名", required = true, schema = @Schema(type = "string"))
    @Parameter(in = ParameterIn.QUERY, name = "download", description = "true 表示本次请求必须由 ZFile 返回附件；省略或 false 使用存储源展示配置",
            schema = @Schema(type = "boolean", defaultValue = "false"))
    public ResponseEntity<?> downloadShareFile(
            @PathVariable String shareKey,
            @RequestParam String path,
            @RequestParam String sign,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            boolean download = RequestHolder.isDownloadRequested(request);
            String actualDownloadUrl = shareLinkFileService.getShareFileDownloadUrl(shareKey, path, sign, download);

            String proxyDispatchPath = LocalProxyDownloadUtils.resolveDispatchPath(actualDownloadUrl, systemConfigService.getAxiosFromDomainOrSetting());
            if (proxyDispatchPath != null) {
                request.setAttribute(RequestHolder.DOWNLOAD_ATTACHMENT_ATTRIBUTE, download);
                request.getRequestDispatcher(proxyDispatchPath).forward(request, response);
                return null;
            }

            if (download) {
                throw new BizException(ErrorCode.BIZ_UNSUPPORTED_PROXY_DOWNLOAD);
            }

            return ResponseEntity.status(302)
                    .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate, private")
                    .header(HttpHeaders.PRAGMA, "no-cache")
                    .header(HttpHeaders.EXPIRES, "0")
                    .header(HttpHeaders.LOCATION, actualDownloadUrl)
                    .build();

        } catch (BizException | SystemException e) {
            throw e;
        } catch (Exception e) {
            log.error("分享文件下载失败, shareKey: {}, path: {}", shareKey, path, e);
            throw new BizException(ErrorCode.BIZ_SHARE_FILE_DOWNLOAD_ERROR,
                    ErrorCode.BIZ_SHARE_FILE_DOWNLOAD_ERROR.getMessage() + ": " + e.getMessage(), e);
        }
    }

    @ApiOperationSupport(order = 7)
    @Operation(summary = "取消分享", description = "删除指定的分享链接")
    @DeleteMapping("/{shareKey}")
    @DemoDisable
    @Parameter(in = ParameterIn.PATH, name = "shareKey", description = "分享链接key", required = true, schema = @Schema(type = "string"))
    @SaCheckLogin
    public AjaxJson<Boolean> deleteShare(@PathVariable String shareKey) {
        shareLinkService.deleteShareLink(shareKey);
        return AjaxJson.getSuccessData(true);
    }

    @ApiOperationSupport(order = 8)
    @Operation(summary = "获取用户分享列表", description = "获取当前用户创建的分享链接（支持分页与筛选）")
    @GetMapping("/list")
    public AjaxJson<List<ShareLinkResult>> getUserShareList(@Valid @ModelAttribute ShareLinkListRequest request) {
        Page<ShareLinkResult> result = shareLinkService.getUserShareList(request);
        return AjaxJson.getPageData(result.getTotal(), result.getRecords());
    }

    @ApiOperationSupport(order = 9)
    @Operation(summary = "清理过期分享", description = "删除当前登录用户已过期的分享链接")
    @DeleteMapping("/expired")
    @DemoDisable
    @SaCheckLogin
    public AjaxJson<Integer> deleteExpiredShares() {
        Integer currentUserId = ZFileAuthUtil.getCurrentUserId();
        int deletedCount = shareLinkService.deleteExpiredLinksByUserId(currentUserId);
        return AjaxJson.getSuccessData(deletedCount);
    }

    @ApiOperationSupport(order = 11)
    @Operation(summary = "清空我的全部分享", description = "删除当前登录用户的全部分享链接（不限是否过期），匿名用户无权操作")
    @DeleteMapping("/all")
    @DemoDisable
    @SaCheckLogin
    public AjaxJson<Integer> deleteAllMyShares() {
        Integer currentUserId = ZFileAuthUtil.getCurrentUserId();
        int deletedCount = shareLinkService.deleteAllLinksByUserId(currentUserId);
        return AjaxJson.getSuccessData(deletedCount);
    }

    @ApiOperationSupport(order = 10)
    @Operation(summary = "导出当前用户分享列表", description = "按当前查询条件导出当前登录用户的分享记录；不包含分享密码列")
    @GetMapping("/export")
    @SaCheckLogin
    public void exportUserShares(@ModelAttribute ShareLinkListRequest request, HttpServletResponse response)
            throws IOException {
        List<ShareLinkResult> records = shareLinkService.getUserShareExportList(request);
        ExcelExportUtils.write(response, "我的分享",
                ShareLinkFormatUtils.exportColumns(systemConfigService.getAxiosFromDomainOrSetting(), false), records);
    }

}