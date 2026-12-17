package com.xtpeach.tiny.file.module.storage.service.query;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.biz.InvalidStorageSourceBizException;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.storage.context.StorageSourceContext;
import com.xtpeach.tiny.file.module.storage.service.StorageSourceService;
import com.xtpeach.tiny.file.module.storage.service.base.AbstractBaseFileService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 存储源解析器。
 *
 * @author zhaojun
 */
@Service
public class StorageSourceResolver {

    @Resource
    private StorageSourceService storageSourceService;

    /**
     * 根据存储源 key 获取服务。
     *
     * @param   storageKey
     *          存储源 key
     *
     * @return  存储源服务
     */
    public AbstractBaseFileService<?> getByStorageKey(String storageKey) {
        return StorageSourceContext.getByStorageKey(storageKey);
    }

    /**
     * 根据存储源 ID 获取服务。
     *
     * @param   storageId
     *          存储源 ID
     *
     * @return  存储源服务
     */
    public AbstractBaseFileService<?> getByStorageId(Integer storageId) {
        return StorageSourceContext.getByStorageId(storageId);
    }

    /**
     * 获取已保存存储源的服务，区分存储源不存在与存在但未完成初始化两种情况。
     *
     * @param   storageId
     *          存储源 ID
     *
     * @return  存储源服务
     *
     * @throws  BizException
     *          存储源记录不存在时抛出 {@link ErrorCode#BIZ_STORAGE_NOT_FOUND}
     *
     * @throws  InvalidStorageSourceBizException
     *          存储源记录存在但运行时上下文中没有可用服务
     */
    public AbstractBaseFileService<?> getSavedByStorageId(Integer storageId) {
        try {
            return StorageSourceContext.getByStorageId(storageId);
        } catch (InvalidStorageSourceBizException e) {
            if (storageId != null && storageSourceService.findById(storageId) == null) {
                throw new BizException(ErrorCode.BIZ_STORAGE_NOT_FOUND);
            }
            throw e;
        }
    }

}