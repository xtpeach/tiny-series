package com.xtpeach.tiny.file.module.config.service;

import com.xtpeach.tiny.file.core.exception.SpaFallbackRenderer;
import com.xtpeach.tiny.file.module.config.controller.FrontIndexController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * SPA 回退页面渲染器实现, 委托前端首页 Controller 渲染带标题和图标的 index.html.
 *
 * @author zhaojun
 */
@Component
@RequiredArgsConstructor
public class SpaFallbackRendererImpl implements SpaFallbackRenderer {

    private final FrontIndexController frontIndexController;

    @Override
    public ResponseEntity<String> render() {
        return frontIndexController.redirect();
    }

}