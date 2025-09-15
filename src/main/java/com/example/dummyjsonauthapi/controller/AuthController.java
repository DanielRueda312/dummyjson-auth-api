package com.example.dummyjsonauthapi.controller;

import com.example.dummyjsonauthapi.dto.LoginRequest;
import com.example.dummyjsonauthapi.dto.LoginResponse;
import com.example.dummyjsonauthapi.dto.UserInfo;
import com.example.dummyjsonauthapi.entity.LoginLog;
import com.example.dummyjsonauthapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final AuthService authService;
    
    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return authService.authenticate(loginRequest);
    }
    
    @GetMapping("/me")
    public ResponseEntity<UserInfo> getCurrentUser(@RequestHeader("Authorization") String authorization) {
        String accessToken = authorization.replace("Bearer ", "");
        return authService.getCurrentUser(accessToken);
    }
    
}
