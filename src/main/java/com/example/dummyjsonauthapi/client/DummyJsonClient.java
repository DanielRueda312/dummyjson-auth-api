package com.example.dummyjsonauthapi.client;

import com.example.dummyjsonauthapi.dto.LoginRequest;
import com.example.dummyjsonauthapi.dto.LoginResponse;
import com.example.dummyjsonauthapi.dto.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "dummyJsonClient", url = "https://dummyjson.com")
public interface DummyJsonClient {
    
    @PostMapping("/auth/login")
    ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest);
    
    @GetMapping("/auth/me")
    ResponseEntity<Object> getCurrentUser(@RequestHeader("Cookie") String cookie);
    
    @GetMapping("/users")
    ResponseEntity<Object> getUsers();
}

