package com.xtpeach.tiny.file.module.link.aspect;

import com.xtpeach.tiny.file.core.util.ClientIpUtils;
import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import com.xtpeach.tiny.file.module.config.model.dto.SystemConfigDTO;
import com.xtpeach.tiny.file.module.config.service.SystemConfigService;
import com.xtpeach.tiny.file.module.link.cache.LinkRateLimiterCache;
import com.xtpeach.tiny.file.module.storage.annotation.LinkRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 按 {@link LinkRateLimiter} 限制请求频率。
 *
 * @author zhaojun
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LinkRateLimiterAspect {

    private final HttpServletRequest httpServletRequest;

    private final SystemConfigService systemConfigService;

    private final LinkRateLimiterCache linkRateLimiterCache;

    @Around(value = "@annotation(com.xtpeach.tiny.file.module.storage.annotation.LinkRateLimiter)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        SystemConfigDTO systemConfig = systemConfigService.getSystemConfig();
        Integer linkLimitSecond = systemConfig.getLinkLimitSecond();
        Integer linkDownloadLimit = systemConfig.getLinkDownloadLimit();
        if (linkLimitSecond == null || linkDownloadLimit == null || linkLimitSecond == 0 || linkDownloadLimit == 0) {
            return point.proceed();
        }

        String clientIP = ClientIpUtils.getRequiredClientIp(httpServletRequest);
        // 计数条目随时可能过期，取到 null 即开启新的计数窗口
        AtomicInteger atomicInteger = linkRateLimiterCache.get(clientIP, false);
        if (atomicInteger == null) {
            linkRateLimiterCache.put(clientIP, new AtomicInteger(1), linkLimitSecond * 1000L);
        } else if (atomicInteger.incrementAndGet() > linkDownloadLimit) {
            throw new BizException(ErrorCode.BIZ_ACCESS_TOO_FREQUENT);
        }

        return point.proceed();
    }

}