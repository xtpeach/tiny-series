package com.xtpeach.tiny.file.module.storage.service.query;

import com.xtpeach.tiny.file.module.storage.chain.FileContext;
import com.xtpeach.tiny.file.module.storage.chain.command.FileAccessPermissionVerifyCommand;
import com.xtpeach.tiny.file.module.storage.chain.command.FileDownloadPermissionCommand;
import com.xtpeach.tiny.file.module.storage.chain.command.FileHiddenCommand;
import com.xtpeach.tiny.file.module.storage.chain.command.FileSortCommand;
import com.xtpeach.tiny.file.module.storage.chain.command.FolderPasswordMarkCommand;
import com.xtpeach.tiny.file.module.storage.chain.command.FolderPasswordVerifyCommand;
import com.xtpeach.tiny.file.module.storage.extension.FileListAccessFilter;
import com.xtpeach.tiny.file.module.storage.model.request.base.FileListRequest;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseListAppRequest;
import com.xtpeach.tiny.file.module.storage.service.query.model.BrowseSceneResolved;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件列表规则执行器。
 *
 * @author zhaojun
 */
@Service
public class FileListRuleExecutor {

    @Resource
    private FileAccessPermissionVerifyCommand fileAccessPermissionVerifyCommand;

    @Resource
    private FolderPasswordVerifyCommand folderPasswordVerifyCommand;

    @Resource
    private FileHiddenCommand fileHiddenCommand;

    @Resource
    private FileListAccessFilter fileListAccessFilter;

    @Resource
    private FileSortCommand fileSortCommand;

    @Resource
    private FileDownloadPermissionCommand fileDownloadPermissionCommand;

    @Resource
    private FolderPasswordMarkCommand folderPasswordMarkCommand;

    /**
     * 按固定业务顺序执行文件列表规则。
     *
     * @param   resolved
     *          浏览场景解析结果
     *
     * @param   request
     *          浏览请求
     *
     * @param   fileItemList
     *          原始文件列表
     *
     * @return  规则执行后的文件上下文
     */
    public FileContext execute(BrowseSceneResolved resolved,
                               BrowseListAppRequest request,
                               List<FileItemResult> fileItemList) {
        FileListRequest fileListRequest = new FileListRequest();
        fileListRequest.setStorageKey(resolved.getStorageKey());
        fileListRequest.setPath(request.getPath());
        fileListRequest.setPassword(request.getFolderPassword());
        fileListRequest.setOrderBy(request.getOrderBy());
        fileListRequest.setOrderDirection(request.getOrderDirection());

        FileContext fileContext = FileContext.builder()
                .storageId(resolved.getStorageId())
                .fileListRequest(fileListRequest)
                .fileItemList(fileItemList)
                .fileService(resolved.getFileService())
                .operatorUserId(resolved.getOperatorUserId())
                .build();
        fileAccessPermissionVerifyCommand.execute(fileContext);
        folderPasswordVerifyCommand.execute(fileContext);
        fileHiddenCommand.execute(fileContext);
        fileListAccessFilter.execute(fileContext);
        fileSortCommand.execute(fileContext);
        fileDownloadPermissionCommand.execute(fileContext);
        folderPasswordMarkCommand.execute(fileContext);
        return fileContext;
    }

}