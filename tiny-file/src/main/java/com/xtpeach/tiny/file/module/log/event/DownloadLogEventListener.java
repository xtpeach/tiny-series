package com.xtpeach.tiny.file.module.log.event;

import com.xtpeach.tiny.file.module.log.service.DownloadLogService;
import jakarta.annotation.Resource;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 下载日志事件监听器，交由 {@link DownloadLogService#batchSaveAsync} 异步写入。
 *
 * @author zhaojun
 */
@Component
public class DownloadLogEventListener {

    @Resource
    private DownloadLogService downloadLogService;

    @EventListener
    public void handleDownloadLogEvent(DownloadLogEvent event) {
        downloadLogService.batchSaveAsync(List.of(event.getDownloadLog()));
    }

}