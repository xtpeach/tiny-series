package com.xtpeach.tiny.file.module.filter.service;

import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.core.util.FileUtils;
import com.xtpeach.tiny.file.core.util.StringUtils;
import com.xtpeach.tiny.file.module.filter.model.dto.FilterConfigPreviewDTO;
import com.xtpeach.tiny.file.module.filter.model.dto.FilterConfigPreviewItemDTO;
import com.xtpeach.tiny.file.module.filter.model.entity.FilterConfig;
import com.xtpeach.tiny.file.module.filter.model.enums.FilterConfigHiddenModeEnum;
import com.xtpeach.tiny.file.module.filter.model.request.FilterConfigPreviewRequest;
import com.xtpeach.tiny.file.module.storage.model.enums.FileOperatorTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.enums.FileTypeEnum;
import com.xtpeach.tiny.file.module.storage.model.request.BrowseStorageContentRequest;
import com.xtpeach.tiny.file.module.storage.model.result.StorageContentBrowseItemResult;
import com.xtpeach.tiny.file.module.storage.model.result.StorageContentBrowseResult;
import com.xtpeach.tiny.file.module.storage.service.StorageContentBrowseService;
import com.xtpeach.tiny.file.module.storage.service.StorageRuleMatcher;
import com.xtpeach.tiny.file.module.user.service.UserStorageSourceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 过滤规则效果预览服务.
 * 判断方式与实际访问一致：隐藏看路径本身；禁止访问只拦截路径本身命中的目录；
 * 禁止下载看文件本身和直接上级目录命中的禁止下载规则，以及文件本身命中的禁止访问规则.
 *
 * @author zhaojun
 */
@Service
public class FilterConfigPreviewService {

    private static final String RULE_NAME = "过滤规则";

    @Resource
    private StorageContentBrowseService storageContentBrowseService;

    @Resource
    private UserStorageSourceService userStorageSourceService;

    /**
     * 按指定身份、时间点和草稿规则预览存储源当前目录的过滤效果.
     *
     * @param   storageId
     *          存储源 ID
     *
     * @param   request
     *          预览请求
     *
     * @return  当前目录及其内容的过滤结果
     */
    public FilterConfigPreviewDTO preview(Integer storageId, FilterConfigPreviewRequest request) {
        List<FilterConfig> rules = request.getRules();
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i) == null || rules.get(i).getMode() == null) {
                throw new BizException(ErrorCode.BIZ_BAD_REQUEST, "第 " + (i + 1) + " 条规则缺少过滤模式");
            }
        }

        String rootPath = userStorageSourceService.getRootPathOrRoot(request.getUserId(), storageId);
        BrowseStorageContentRequest browseRequest = new BrowseStorageContentRequest();
        browseRequest.setPath(request.getPath());
        browseRequest.setRootPath(rootPath);
        browseRequest.setIncludeFiles(true);
        StorageContentBrowseResult browseResult = storageContentBrowseService.browse(storageId, browseRequest);

        boolean exempt = userStorageSourceService.hasUserStorageOperatorPermission(
                request.getUserId(), storageId, FileOperatorTypeEnum.IGNORE_HIDDEN);
        Date at = request.getAt() == null ? new Date() : request.getAt();

        FilterConfigPreviewDTO result = new FilterConfigPreviewDTO();
        result.setPath(browseResult.getVisiblePath());
        result.setRootPath(rootPath);
        result.setTruncated(browseResult.isTruncated());
        result.setExempt(exempt);
        if (!StringUtils.equals(browseResult.getVisiblePath(), StringUtils.SLASH)) {
            result.setCurrent(evaluate(rules, FileUtils.getName(browseResult.getVisiblePath()),
                    FileTypeEnum.FOLDER, browseResult.getVisiblePath(), at, exempt));
        }
        result.setItems(browseResult.getItems().stream()
                .map(item -> toPreviewItem(rules, item, at, exempt))
                .toList());
        return result;
    }

    private FilterConfigPreviewItemDTO toPreviewItem(List<FilterConfig> rules, StorageContentBrowseItemResult item,
                                                     Date at, boolean exempt) {
        return evaluate(rules, item.getName(), item.getType(), item.getVisibleFullPath(), at, exempt);
    }

    private FilterConfigPreviewItemDTO evaluate(List<FilterConfig> rules, String name, FileTypeEnum type,
                                                String path, Date at, boolean exempt) {
        FilterConfigPreviewItemDTO result = new FilterConfigPreviewItemDTO();
        result.setName(name);
        result.setType(type);
        result.setVisibleFullPath(path);
        if (exempt) {
            return result;
        }

        boolean folder = type == FileTypeEnum.FOLDER;
        List<Integer> matched = StorageRuleMatcher.matchedIndexes(rules, path, at, RULE_NAME);
        result.setMatchedRuleIndexes(matched);
        result.setHidden(!matched.isEmpty());
        if (folder) {
            result.setAccessDenied(hasMode(rules, matched, FilterConfigHiddenModeEnum.INACCESSIBLE));
            return result;
        }

        List<Integer> parentDownload = StorageRuleMatcher.matchedIndexes(rules, FileUtils.getParentPath(path), at, RULE_NAME)
                .stream()
                .filter(index -> rules.get(index).getMode() == FilterConfigHiddenModeEnum.DISABLE_DOWNLOAD)
                .toList();
        result.setParentDownloadRuleIndexes(parentDownload);
        result.setDownloadDenied(!parentDownload.isEmpty()
                || hasMode(rules, matched, FilterConfigHiddenModeEnum.DISABLE_DOWNLOAD)
                || hasMode(rules, matched, FilterConfigHiddenModeEnum.INACCESSIBLE));
        return result;
    }

    private boolean hasMode(List<FilterConfig> rules, List<Integer> indexes, FilterConfigHiddenModeEnum mode) {
        return indexes.stream().anyMatch(index -> rules.get(index).getMode() == mode);
    }

}