package com.example.expense_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "http://localhost:8085")
public interface UserServiceClient {

    @GetMapping("/auth/validate/{userId}")
    Boolean validateUser(@PathVariable Long userId);

    @GetMapping("/auth/user/{email}/id")
    Long getUserIdByEmail(@PathVariable String email);
}
