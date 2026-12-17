package com.xtpeach.tiny.file.module.storage.oauth2.service;

import com.xtpeach.tiny.file.module.storage.model.enums.MicrosoftCloudEnum;
import org.springframework.stereotype.Component;

@Component
public class OneDriveChinaOAuth2ServiceImpl extends AbstractMicrosoftOAuth2Service {

    @Override
    protected MicrosoftCloudEnum getCloud() {
        return MicrosoftCloudEnum.CHINA;
    }

}