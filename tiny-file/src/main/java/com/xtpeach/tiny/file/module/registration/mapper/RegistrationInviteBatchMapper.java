package com.xtpeach.tiny.file.module.registration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xtpeach.tiny.file.module.registration.model.entity.RegistrationInviteBatch;
import com.xtpeach.tiny.file.module.registration.model.result.RegistrationInviteBatchResult;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RegistrationInviteBatchMapper extends BaseMapper<RegistrationInviteBatch> {

    /**
     * 查询批次及使用次数汇总。
     *
     * @return  批次管理列表
     */
    List<RegistrationInviteBatchResult> selectManagementList();

}