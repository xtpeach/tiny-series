package com.xtpeach.tiny.file.module.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xtpeach.tiny.file.module.log.model.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}