package com.xtpeach.tiny.file.module.storage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xtpeach.tiny.file.module.storage.model.entity.NetworkProxy;
import org.apache.ibatis.annotations.Mapper;

/**
 * 网络出站代理 Mapper。
 *
 * @author zhaojun
 */
@Mapper
public interface NetworkProxyMapper extends BaseMapper<NetworkProxy> {

}