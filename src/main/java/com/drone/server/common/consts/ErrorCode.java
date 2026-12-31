package com.drone.server.common.consts;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    DRONE_NOT_FOUND(HttpStatus.NOT_FOUND, "Drone not found."),

    INSUFFICIENT_BATTERY(HttpStatus.CONFLICT, "Drone must be at least 25% battery."),
    LOAD_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "Drone maximum load capacity exceeded."),
    DRONE_NOT_AVAILABLE(HttpStatus.CONFLICT, "Drone is not available for loading medication."),
    DUPLICATE_DRONE_SERIAL_NUMBER(HttpStatus.CONFLICT, "Drone with specified serial number already exists."),

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Request validation failed.");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() { return status;}
    public String defaultMessage() { return defaultMessage; }
}
