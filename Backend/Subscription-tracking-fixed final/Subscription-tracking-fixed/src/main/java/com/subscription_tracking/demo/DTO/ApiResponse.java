package com.subscription_tracking.demo.DTO;

import lombok.Data;

@Data
public class ApiResponse<T>
{
    private boolean success;
    private String message;
    private T data;

    public ApiResponse(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }
}
