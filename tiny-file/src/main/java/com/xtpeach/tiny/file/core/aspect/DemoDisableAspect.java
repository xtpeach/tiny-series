package com.xtpeach.tiny.file.core.aspect;

import com.xtpeach.tiny.file.core.annotation.DemoDisable;
import com.xtpeach.tiny.file.core.config.ZFileProperties;
import com.xtpeach.tiny.file.core.exception.ErrorCode;
import com.xtpeach.tiny.file.core.exception.core.BizException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 通过注解 {@link DemoDisable} 限制演示系统不可操作的功能.
 *
 * @author zhaojun
 */
@Aspect
@Component
public class DemoDisableAspect {

    private final ZFileProperties zFileProperties;

    public DemoDisableAspect(ZFileProperties zFileProperties) {
        this.zFileProperties = zFileProperties;
    }

    @Pointcut("@annotation(com.xtpeach.tiny.file.core.annotation.DemoDisable)")
    public void demoDisable() {
    }

    /**
     * 在标记了 {@link DemoDisable} 注解的方法执行前拦截, 演示站点下直接拒绝操作.
     *
     * @param joinPoint 切点
     */
    @Before("demoDisable()")
    public void before(JoinPoint joinPoint) {
        if (zFileProperties.isDemoSite()) {
            throw new BizException(ErrorCode.DEMO_SITE_DISABLE_OPERATOR);
        }
    }

}