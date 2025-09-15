package com.example.dummyjsonauthapi.service;

import com.example.dummyjsonauthapi.client.DummyJsonClient;
import com.example.dummyjsonauthapi.dto.LoginRequest;
import com.example.dummyjsonauthapi.dto.LoginResponse;
import com.example.dummyjsonauthapi.dto.UserInfo;
import com.example.dummyjsonauthapi.entity.LoginLog;
import com.example.dummyjsonauthapi.repository.LoginLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private DummyJsonClient dummyJsonClient;
    
    @Mock
    private LoginLogRepository loginLogRepository;
    
    @InjectMocks
    private AuthService authService;
    
    private LoginRequest loginRequest;
    private LoginResponse loginResponse;
    private UserInfo userInfo;
    
    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest("emilys", "emilyspass");
        
        loginResponse = new LoginResponse();
        loginResponse.setId("1");
        loginResponse.setUsername("emilys");
        loginResponse.setEmail("emily@example.com");
        loginResponse.setAccessToken("access_token_123");
        loginResponse.setRefreshToken("refresh_token_123");
        
        userInfo = new UserInfo();
        userInfo.setId("1");
        userInfo.setUsername("emilys");
        userInfo.setEmail("emily@example.com");
        userInfo.setFirstName("Emily");
        userInfo.setLastName("Smith");
    }
    
    @Test
    void authenticate_SuccessfulLogin_ReturnsLoginResponse() {
        // Arrange
        when(dummyJsonClient.login(any(LoginRequest.class)))
            .thenReturn(ResponseEntity.ok(loginResponse));
        when(dummyJsonClient.getCurrentUser(anyString()))
            .thenReturn(ResponseEntity.ok(userInfo));
        when(loginLogRepository.save(any(LoginLog.class)))
            .thenReturn(new LoginLog());
        
        // Act
        ResponseEntity<LoginResponse> result = authService.authenticate(loginRequest);
        
        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("emilys", result.getBody().getUsername());
        assertEquals("access_token_123", result.getBody().getAccessToken());
        
        verify(dummyJsonClient).login(loginRequest);
        verify(dummyJsonClient).getCurrentUser("accessToken=access_token_123");
        verify(loginLogRepository).save(any(LoginLog.class));
    }
    
    @Test
    void authenticate_InvalidCredentials_ReturnsUnauthorized() {
        // Arrange
        when(dummyJsonClient.login(any(LoginRequest.class)))
            .thenReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        
        // Act
        ResponseEntity<LoginResponse> result = authService.authenticate(loginRequest);
        
        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        
        verify(dummyJsonClient).login(loginRequest);
        verify(dummyJsonClient, never()).getCurrentUser(anyString());
        verify(loginLogRepository, never()).save(any(LoginLog.class));
    }
    
    @Test
    void authenticate_UserInfoCallFails_ReturnsUnauthorized() {
        // Arrange
        when(dummyJsonClient.login(any(LoginRequest.class)))
            .thenReturn(ResponseEntity.ok(loginResponse));
        when(dummyJsonClient.getCurrentUser(anyString()))
            .thenReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        
        // Act
        ResponseEntity<LoginResponse> result = authService.authenticate(loginRequest);
        
        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        
        verify(dummyJsonClient).login(loginRequest);
        verify(dummyJsonClient).getCurrentUser("accessToken=access_token_123");
        verify(loginLogRepository, never()).save(any(LoginLog.class));
    }
    
}
