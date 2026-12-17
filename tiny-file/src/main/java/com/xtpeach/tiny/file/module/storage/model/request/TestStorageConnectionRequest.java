package com.xtpeach.tiny.file.module.storage.model.request;

import com.xtpeach.tiny.file.module.storage.model.dto.StorageSourceAllParamDTO;
import com.xtpeach.tiny.file.module.storage.model.enums.StorageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "存储源连接测试请求")
public class TestStorageConnectionRequest {

    @Schema(title = "存储源类型", example = "ftp")
    private StorageTypeEnum type;

    @Schema(title = "存储源所有参数")
    private StorageSourceAllParamDTO storageSourceAllParam;

}