package com.xtpeach.tiny.file.module.log.controller;

import com.xtpeach.tiny.file.core.util.AjaxJson;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.log.model.entity.DownloadLog;
import com.xtpeach.tiny.file.module.log.model.request.ReportDownloadLogRequest;
import com.xtpeach.tiny.file.module.log.service.DownloadLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 下载日志上报接口（前端延迟分批上报）
 *
 * @author zhaojun
 */
@Tag(name = "下载日志模块")
@Slf4j
@RestController
@RequestMapping("/api/log")
public class DownloadLogController {

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private DownloadLogService downloadLogService;

    /**
     * 批量上报下载日志（前端延迟分批上报）
     *
     * @param   requests
     *          下载日志请求列表
     *
     * @return  操作结果
     */
    @Operation(summary = "批量上报下载日志")
    @PostMapping("/download/batch")
    public AjaxJson<Void> reportDownloadLogBatch(@RequestBody @Valid List<ReportDownloadLogRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return AjaxJson.getSuccess();
        }

        SystemConfigDTO config = systemConfigService.getSystemConfig();
        List<DownloadLog> logs = new ArrayList<>(requests.size());

        for (ReportDownloadLogRequest request : requests) {
            if (!shouldRecord(request, config)) {
                continue;
            }
            Date createTime = request.getTimestamp() == null ? null : new Date(request.getTimestamp());
            DownloadLog logEntity = new DownloadLog(
                    request.getDownloadType(),
                    request.getPath(),
                    request.getStorageKey(),
                    null,
                    request.getShareKey(),
                    request.getFileCount(),
                    request.getFileList(),
                    createTime
            );
            logs.add(logEntity);
        }

        if (!logs.isEmpty()) {
            downloadLogService.batchSaveAsync(logs);
        }

        return AjaxJson.getSuccess();
    }

    /**
     * 根据配置判断是否需要记录该类型的日志
     */
    private boolean shouldRecord(ReportDownloadLogRequest request, SystemConfigDTO config) {
        String type = request.getDownloadType();
        if (DownloadLog.DOWNLOAD_TYPE_PREVIEW.equals(type)) {
            return BooleanUtils.isTrue(config.getRecordPreviewLog());
        }
        return BooleanUtils.isTrue(config.getRecordFrontendDownloadLog());
    }

}