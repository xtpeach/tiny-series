package com.xtpeach.tiny.file.module.mcp.extension;

import com.xtpeach.tiny.file.module.storage.model.bo.StorageSourceParamDef;

import java.util.Collection;
import java.util.Set;

public interface McpStorageFieldGuard {

    /** definitions 来自当前存储源的 StorageSourceSupport，submittedFields 只含本次显式提交的字段。 */
    void check(Collection<StorageSourceParamDef> definitions, Set<String> submittedFields);

}