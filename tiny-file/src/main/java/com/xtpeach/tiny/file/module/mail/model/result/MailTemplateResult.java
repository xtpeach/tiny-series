package com.xtpeach.tiny.file.module.mail.model.result;

import com.xtpeach.tiny.file.module.mail.model.enums.MailTemplateType;
import lombok.Data;

@Data
public class MailTemplateResult {

    private MailTemplateType type;

    private String subject;

    private String htmlContent;

    private String textContent;

}