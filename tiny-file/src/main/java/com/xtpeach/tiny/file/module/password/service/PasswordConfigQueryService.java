package com.xtpeach.tiny.file.module.password.service;

import com.xtpeach.tiny.file.module.password.mapper.PasswordConfigMapper;
import com.xtpeach.tiny.file.module.password.model.entity.PasswordConfig;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 存储源密码配置查询服务，负责缓存查询。
 *
 * @author zhaojun
 */
@Service
@CacheConfig(cacheNames = "passwordConfig")
public class PasswordConfigQueryService {

    @Resource
    private PasswordConfigMapper passwordConfigMapper;

    /**
     * 根据存储源 ID 查询密码规则列表。
     *
     * @param   storageId
     *          存储源 ID
     *
     * @return  密码规则列表
     */
    @Cacheable(key = "#storageId",
            condition = "#storageId != null")
    public List<PasswordConfig> findByStorageId(Integer storageId) {
        return passwordConfigMapper.findByStorageId(storageId);
    }

}