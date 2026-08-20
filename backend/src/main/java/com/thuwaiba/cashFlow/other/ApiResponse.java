package com.thuwaiba.cashFlow.other;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {
    private Long id;
    private boolean success;
    private boolean logout;
    private String message;
    private Object data;
    private Object dashboard;
    private int status = 200;
    private String token;
    private boolean expiredToken = false;
    private Long number;
    private LocalDateTime timestamp = LocalDateTime.now();

    public ApiResponse(boolean success, Long number, String message) {
        this.success = success;
        this.message = message;
        this.number = number;
    }

    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public ApiResponse(boolean success, boolean logout, String message) {
        this.success = success;
        this.message = message;
        this.logout = logout;
    }

    public ApiResponse(boolean success, String message, boolean expiredToken) {
        this.success = success;
        this.message = message;
        this.expiredToken = expiredToken;
    }

    public ApiResponse(boolean success, String message, Long id) {
        this.success = success;
        this.message = message;
        this.id = id;
    }

    public ApiResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public ApiResponse(boolean success, String message, Object data, String  token) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.token = token;
    }

    public ApiResponse(boolean success, String message, Object data, int status) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.status = status;
    }

    public ApiResponse(boolean success, String message, Object data, Long id, String  token) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.id = id;
        this.token = token;
    }

    public ApiResponse(boolean success, String message, Object data, Long id) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.id = id;
    }

    public ApiResponse() {
    }

}

