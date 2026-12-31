package com.drone.server.common;

import com.drone.server.common.consts.ErrorCode;
import lombok.Getter;

@Getter
public final class ServiceException extends RuntimeException {
    private final ErrorCode code;

    public ServiceException(ErrorCode code) {
        super(code.defaultMessage());
        this.code = code;
    }

    public ServiceException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }
}
