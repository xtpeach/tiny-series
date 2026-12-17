package com.xtpeach.tiny.file.core.net.rest.exception;

import java.io.IOException;

/**
 * 跳转次数超限异常。
 */
public class RestClientRedirectException extends IOException {

    public RestClientRedirectException(String message) {
        super(message);
    }

}