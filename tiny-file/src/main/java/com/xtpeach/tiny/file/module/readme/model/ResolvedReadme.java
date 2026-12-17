package com.xtpeach.tiny.file.module.readme.model;

import com.xtpeach.tiny.file.module.readme.model.enums.ReadmeDisplayModeEnum;

/** 当前目录的展示内容，规则提供规则 ID，自动读取的文件提供用户可见路径。 */
public record ResolvedReadme(Integer readmeConfigId, String readmeText, ReadmeDisplayModeEnum readmeDisplayMode,
                             String readmeFilePath) {

    public static final ResolvedReadme EMPTY = new ResolvedReadme(null, null, ReadmeDisplayModeEnum.BOTTOM, null);

}