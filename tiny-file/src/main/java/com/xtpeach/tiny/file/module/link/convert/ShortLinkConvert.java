package com.xtpeach.tiny.file.module.link.convert;

import com.xtpeach.tiny.file.module.link.model.entity.ShortLink;
import com.xtpeach.tiny.file.module.storage.model.entity.StorageSource;
import com.xtpeach.tiny.file.module.link.model.request.ShortLinkResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

/**
 * 短链实体转换器
 *
 * @author zhaojun
 */
@Component
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ShortLinkConvert {

    @Mapping(source = "shortLink.id", target = "id")
    @Mapping(source = "storageSource.name", target = "storageName")
    @Mapping(source = "storageSource.type", target = "storageType")
    @Mapping(source = "storageSource.key", target = "storageKey")
    ShortLinkResult entityToResultList(ShortLink shortLink, StorageSource storageSource);

}