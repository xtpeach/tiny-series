package com.xtpeach.tiny.file.module.user.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.ExceptionMessageUtils;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.storage.model.result.FileItemResult;
import com.xtpeach.tiny.file.module.storage.model.result.StoragePathItemResult;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import com.xtpeach.tiny.file.module.storage.service.query.StorageSourceResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户存储源授权根路径浏览服务。
 *
 * @author zhaojun
 */
@Slf4j
@Service
public class UserStorageRootPathBrowseService {

    private final UserStorageRootPathNormalizer rootPathNormalizer;

    private final StorageSourceResolver storageSourceResolver;

    /**
     * 创建用户存储源授权根路径浏览服务。
     *
     * @param   rootPathNormalizer
     *          授权根路径规范化器
     *
     * @param   storageSourceResolver
     *          存储源解析器
     */
    public UserStorageRootPathBrowseService(UserStorageRootPathNormalizer rootPathNormalizer,
                                            StorageSourceResolver storageSourceResolver) {
        this.rootPathNormalizer = rootPathNormalizer;
        this.storageSourceResolver = storageSourceResolver;
    }

    /**
     * 从已保存存储源的基础目录开始浏览文件夹。
     *
     * @param   storageId
     *          存储源 ID
     * @param   path
     *          相对存储源基础目录的路径
     * @return  当前路径下的文件夹列表
     */
    public List<StoragePathItemResult> browse(Integer storageId, String path) {
        String normalizedPath = StringUtils.isBlank(path) ? StringUtils.SLASH : rootPathNormalizer.normalize(path);

        try {
            AbstractBaseFileService<?> fileService = storageSourceResolver.getSavedByStorageId(storageId);
            List<FileItemResult> fileList = fileService.fileListInStorageRoot(normalizedPath);
            return StoragePathItemResult.foldersOf(fileList);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            String reason = ExceptionMessageUtils.rootCauseSummary(e);
            log.warn("用户授权根路径浏览失败, storageId: {}, path: {}, reason: {}", storageId, normalizedPath, reason);
            throw new BizException(ErrorCode.BIZ_STORAGE_INIT_ERROR, "浏览失败: " + reason);
        }
    }

}