package com.xtpeach.tiny.file.module.storage.controller.proxy;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.status.NotFoundAccessException;
import com.xtpeach.tiny.file.core.exception.core.ErrorPageBizException;
import com.xtpeach.tiny.file.module.storage.extension.FileAccessRules;
import com.xtpeach.tiny.file.module.storage.util.ProxyDownloadUrlUtils;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.core.util.RequestHolder;
import com.xtpeach.tiny.file.core.util.FileUtils;
import com.xtpeach.tiny.file.core.util.SpringMvcUtils;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.log.event.DownloadLogEvent;
import com.xtpeach.tiny.file.module.log.model.entity.DownloadLog;
import com.xtpeach.tiny.file.module.storage.model.bo.ProxyDownloadSignaturePayload;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractProxyTransferService;
import com.xtpeach.tiny.file.module.storage.service.query.StorageSourceResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;


/**
 * 服务端代理下载 Controller
 *
 * @author zhaojun
 */
@Slf4j
@Tag(name = "服务端代理下载")
@ApiSort(6)
@Controller
@RequiredArgsConstructor
public class ProxyDownloadController {

    /**
     * 直链、短链和签名重定向下载已各自记录下载日志，它们内部转发到代理下载时附加该参数，
     * 代理下载看到该参数即不再重复记录。
     */
    public static final String LOGGED_PARAM = "_logged";

    public static final String LOGGED_PARAM_VALUE = "1";

    private final ApplicationEventPublisher eventPublisher;

    private final SystemConfigService systemConfigService;

    private final StorageSourceResolver storageSourceResolver;

    private final FileAccessRules fileAccessRules;

    @GetMapping("/pd/{storageKey}/**")
    @ApiOperationSupport(order = 1)
    @Operation(summary = "代理下载文件", description ="从已开启服务端代理下载的存储源读取文件并返回文件流，请求须携带生成代理下载地址时签发的签名.")
    @Parameters({
            @Parameter(in = ParameterIn.PATH, name = "storageKey", description = "存储源 key", required = true, schema = @Schema(type = "string")),
            @Parameter(in = ParameterIn.QUERY, name = "signature", description = "代理下载签名", required = true, schema = @Schema(type = "string")),
            @Parameter(in = ParameterIn.QUERY, name = "filename", description = "文件名以 . 开头时单独传递的文件名，此时 URL 路径只到所在目录", example = ".env", schema = @Schema(type = "string"))
    })
    @ResponseBody
    @Parameter(in = ParameterIn.QUERY, name = "download", description = "true 表示本次请求必须由 ZFile 返回附件；省略或 false 使用存储源展示配置",
            schema = @Schema(type = "boolean", defaultValue = "false"))
    public ResponseEntity<org.springframework.core.io.Resource> downAttachment(@PathVariable("storageKey") String storageKey,
                                                                               String signature,
                                                                               @RequestParam(value = "filename", required = false) String filename,
                                                                               HttpServletRequest request) throws Exception {
        String filePath = SpringMvcUtils.getExtractPathWithinPattern();
        filePath = filename != null ? filePath + StringUtils.SLASH + filename : filePath;
        FileUtils.checkPathSecurity(filePath);

        if (StringUtils.isNotEmpty(filename) && filename.contains(StringUtils.SLASH)) {
            throw new ErrorPageBizException(ErrorCode.BIZ_INVALID_FILE_NAME);
        }

        AbstractBaseFileService<?> storageServiceByKey = storageSourceResolver.getByStorageKey(storageKey);
        if (storageServiceByKey == null) {
            throw new NotFoundAccessException(ErrorCode.BIZ_STORAGE_NOT_FOUND);
        }

        // 仅允许访问已启用服务端代理下载的存储源。
        if (!(storageServiceByKey instanceof AbstractProxyTransferService<?> proxyDownloadService)
                || !proxyDownloadService.isProxyDownloadEnabled()) {
            throw new ErrorPageBizException(ErrorCode.BIZ_UNSUPPORTED_PROXY_DOWNLOAD);
        }

        Integer storageId = proxyDownloadService.getStorageId();
        ProxyDownloadSignaturePayload signaturePayload =
                ProxyDownloadUrlUtils.parseAndValidate(storageId, filePath, signature);
        if (signaturePayload == null) {
            throw new ErrorPageBizException(ErrorCode.BIZ_INVALID_SIGNATURE);
        }
        if (fileAccessRules.isEnforced()
                && (signaturePayload.getUserId() == null
                || !fileAccessRules.isDownloadAllowed(signaturePayload.getUserId(), storageId,
                filePath))) {
            throw new ErrorPageBizException(ErrorCode.BIZ_INVALID_SIGNATURE);
        }
        request.setAttribute(AbstractProxyTransferService.REQUEST_ATTRIBUTE_VALIDATED_PROXY_LIMIT_SPEED,
                signaturePayload.getEffectiveProxyLimitSpeed());

        boolean download = Boolean.TRUE.equals(request.getAttribute(RequestHolder.DOWNLOAD_ATTACHMENT_ATTRIBUTE))
                || RequestHolder.isDownloadRequested(request);
        request.setAttribute(RequestHolder.DOWNLOAD_ATTACHMENT_ATTRIBUTE, download);
        ResponseEntity<org.springframework.core.io.Resource> responseEntity = proxyDownloadService.downloadToStream(filePath);

        if (request.getParameter(LOGGED_PARAM) == null) {
            SystemConfigDTO systemConfig = systemConfigService.getSystemConfig();
            if (BooleanUtils.isTrue(systemConfig.getRecordProxyDownloadLog())) {
                DownloadLog downloadLog = new DownloadLog(DownloadLog.DOWNLOAD_TYPE_PROXY, filePath, storageKey, null);
                eventPublisher.publishEvent(new DownloadLogEvent(downloadLog));
                if (log.isDebugEnabled()) {
                    log.debug("记录代理下载日志成功, storageKey: {}, 文件路径: {}", storageKey, filePath);
                }
            }
        }

        return responseEntity;
    }

}