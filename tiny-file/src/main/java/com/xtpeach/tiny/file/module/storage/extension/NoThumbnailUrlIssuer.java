package com.xtpeach.tiny.file.module.storage.extension;

import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseDirectory;
import com.xtpeach.tiny.file.module.share.model.entity.ShareLink;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 不提供缩略图的默认实现，清空存储源自带的缩略图地址；没有其他 {@link ThumbnailUrlIssuer} 时生效。
 *
 * @author zhaojun
 */
@Component
public class NoThumbnailUrlIssuer implements ThumbnailUrlIssuer {

    @Override
    public void issueForList(List<FileItemResult> items, String storageKey, AbstractBaseFileService<?> fileService,
                             Integer ruleUserId, BrowseDirectory directory) {
        clear(items);
    }

    @Override
    public void issueForShare(List<FileItemResult> items, ShareLink shareLink, String relativePath) {
        clear(items);
    }

    private void clear(List<FileItemResult> items) {
        if (items != null) {
            items.forEach(item -> item.setThumbnailUrl(null));
        }
    }

}