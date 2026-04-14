package com.example.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private String email;
    
    public LoginResponse(String token, String email) {
        this.token = token;
        this.email = email;
    }
}
