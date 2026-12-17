package com.xtpeach.tiny.file.module.storage.chain.command;

import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.storage.chain.FileContext;
import com.xtpeach.tiny.file.module.storage.model.request.base.FileListRequest;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import com.xtpeach.tiny.file.module.storage.util.FileComparator;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 根据请求中的排序参数处理文件列表。
 *
 * @author zhaojun
 */
@Service
public class FileSortCommand {

    @Resource
    private SystemConfigService systemConfigService;

    /**
     * 按照请求的排序字段和方向进行文件排序.
     *
     * @param   context
     *          文件列表规则处理上下文
     */
    public void execute(FileContext context) {
        List<FileItemResult> fileItemList = context.getFileItemList();
        FileListRequest fileListRequest = context.getFileListRequest();

        if (fileListRequest.getOrderBy() == null || fileListRequest.getOrderDirection() == null) {
            return;
        }

        // 创建副本, 防止排序和过滤对原数据产生影响
        List<FileItemResult> copyList = new ArrayList<>(fileItemList);

        boolean folderFirst = systemConfigService.getSystemConfig().getFolderFirst() != Boolean.FALSE;

        copyList.sort(new FileComparator(fileListRequest.getOrderBy(), fileListRequest.getOrderDirection(), folderFirst));
        context.setFileItemList(copyList);
    }

}