package com.xtpeach.tiny.file.module.onlyoffice.service;

import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.onlyoffice.model.OnlyOfficeCallback;
import com.xtpeach.tiny.file.module.onlyoffice.model.OnlyOfficeFile;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractProxyTransferService;
import org.springframework.stereotype.Component;

/**
 * 不记录文档历史的默认实现，没有其他 {@link OnlyOfficeHistoryRecorder} 时生效。
 *
 * @author zhaojun
 */
@Component
public class DisabledOnlyOfficeHistoryRecorder implements OnlyOfficeHistoryRecorder {

    @Override
    public boolean isEnabled(SystemConfigDTO systemConfig) {
        return false;
    }

    @Override
    public void saveWithHistory(OnlyOfficeFile file, OnlyOfficeCallback callback,
                                AbstractProxyTransferService<?> fileService, String onlyOfficeUrl) {
        throw new IllegalStateException("文档历史未启用");
    }

    @Override
    public void recordFailedCallback(OnlyOfficeCallback callback) {
        throw new IllegalStateException("文档历史未启用");
    }

}