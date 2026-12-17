package com.xtpeach.tiny.file.module.password.model.request;

import com.xtpeach.tiny.file.module.password.model.entity.PasswordConfig;
import com.xtpeach.tiny.file.module.storage.model.request.FolderRulePreviewRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 密码文件夹规则效果预览请求.
 *
 * @author zhaojun
 */
@Getter
@Setter
@Schema(title = "密码文件夹规则效果预览请求")
public class PasswordConfigPreviewRequest extends FolderRulePreviewRequest {

    @NotNull
    @Schema(title = "参与预览的规则, 可包含未保存的修改", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<PasswordConfig> rules;

}