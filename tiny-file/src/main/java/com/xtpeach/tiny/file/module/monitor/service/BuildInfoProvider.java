package com.xtpeach.tiny.file.module.monitor.service;

import com.xtpeach.tiny.file.core.cli.VersionCli;
import com.xtpeach.tiny.file.module.monitor.model.result.BuildInfoResult;
import org.springframework.stereotype.Component;

/**
 * 启动时读取并缓存构建信息，读取规则见 {@link VersionCli#buildInfo()}。
 *
 * @author zhaojun
 */
@Component
public class BuildInfoProvider {

    private final BuildInfoResult buildInfo;

    public BuildInfoProvider() {
        VersionCli.BuildInfo source = VersionCli.buildInfo();
        BuildInfoResult result = new BuildInfoResult();
        result.setVersion(source.version());
        result.setGitCommitId(source.gitCommitId());
        result.setGitCommitTime(source.gitCommitTime());
        result.setBuildTime(source.buildTime());
        this.buildInfo = result;
    }

    /**
     * 获取进程内缓存的后端构建信息.
     *
     * @return  后端构建信息
     */
    public BuildInfoResult get() {
        return buildInfo;
    }

}