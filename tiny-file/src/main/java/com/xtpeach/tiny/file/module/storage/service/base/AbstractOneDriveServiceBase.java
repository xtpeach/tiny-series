package com.xtpeach.tiny.file.module.storage.service.base;

import com.xtpeach.tiny.file.module.storage.model.param.OneDriveParam;

/**
 * @author zhaojun
 */
public abstract class AbstractOneDriveServiceBase<P extends OneDriveParam> extends AbstractMicrosoftDriveService<P> {

    @Override
    public String getType() {
        return "me";
    }

}