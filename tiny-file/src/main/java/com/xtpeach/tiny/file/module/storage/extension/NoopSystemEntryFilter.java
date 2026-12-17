package com.xtpeach.tiny.file.module.storage.extension;

import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 不移除条目的默认实现，没有其他 {@link SystemEntryFilter} 时生效。
 *
 * @author zhaojun
 */
@Component
public class NoopSystemEntryFilter implements SystemEntryFilter {

    @Override
    public List<FileItemResult> filter(List<FileItemResult> items) {
        return items;
    }

}