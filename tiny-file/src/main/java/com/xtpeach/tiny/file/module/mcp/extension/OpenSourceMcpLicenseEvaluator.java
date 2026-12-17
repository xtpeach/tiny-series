package com.xtpeach.tiny.file.module.mcp.extension;

import com.xtpeach.tiny.file.module.mcp.McpLicenseTier;
import org.springframework.stereotype.Component;

@Component
public class OpenSourceMcpLicenseEvaluator implements McpLicenseEvaluator {

    @Override
    public boolean satisfies(McpLicenseTier tier) {
        return tier == McpLicenseTier.OPEN_SOURCE;
    }

}