package com.xtpeach.tiny.file.module.mcp.extension;

import com.xtpeach.tiny.file.module.mcp.McpLicenseTier;

import java.util.List;

public interface McpLicenseEvaluator {

    boolean satisfies(McpLicenseTier tier);

    default List<String> unlockedCapabilities() {
        return List.of();
    }

}