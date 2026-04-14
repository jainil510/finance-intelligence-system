package com.example.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiResponse {
    private String message;
    private boolean success;
    
    public ApiResponse(String message) {
        this.message = message;
        this.success = true;
    }
}
