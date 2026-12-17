package com.xtpeach.tiny.file.module.storage.extension;

import com.xtpeach.tiny.file.module.storage.enums.StorageParamItemAnnoEnum;
import com.xtpeach.tiny.file.module.storage.model.bo.StorageSourceParamDef;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.function.Predicate;

/**
 * 不补充参数定义的默认实现，没有其他 {@link StorageParamDefCustomizer} 时生效。
 *
 * @author zhaojun
 */
@Component
public class NoopStorageParamDefCustomizer implements StorageParamDefCustomizer {

    @Override
    public void customize(Field field, StorageSourceParamDef def, Predicate<StorageParamItemAnnoEnum> writable) {
    }

}