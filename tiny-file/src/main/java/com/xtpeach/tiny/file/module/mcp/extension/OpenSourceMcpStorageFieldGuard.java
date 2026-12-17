package com.xtpeach.tiny.file.module.mcp.extension;

import com.xtpeach.tiny.file.module.storage.model.bo.StorageSourceParamDef;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;

@Component
public class OpenSourceMcpStorageFieldGuard implements McpStorageFieldGuard {

    @Override
    public void check(Collection<StorageSourceParamDef> definitions, Set<String> submittedFields) {
    }

}