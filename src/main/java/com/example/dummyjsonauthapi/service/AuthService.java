package com.example.dummyjsonauthapi.service;

import com.example.dummyjsonauthapi.client.DummyJsonClient;
import com.example.dummyjsonauthapi.dto.LoginRequest;
import com.example.dummyjsonauthapi.dto.LoginResponse;
import com.example.dummyjsonauthapi.dto.UserInfo;
import com.example.dummyjsonauthapi.entity.LoginLog;
import com.example.dummyjsonauthapi.repository.LoginLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AuthService {
    
    private final DummyJsonClient dummyJsonClient;
    private final LoginLogRepository loginLogRepository;
    
    @Autowired
    public AuthService(DummyJsonClient dummyJsonClient, LoginLogRepository loginLogRepository) {
        this.dummyJsonClient = dummyJsonClient;
        this.loginLogRepository = loginLogRepository;
    }
    
    public ResponseEntity<LoginResponse> authenticate(LoginRequest loginRequest) {
        try {
            // Llamar a la API de DummyJSON para autenticar
            ResponseEntity<LoginResponse> response = dummyJsonClient.login(loginRequest);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                LoginResponse loginResponse = response.getBody();
                
                // Verificar que el usuario existe llamando a /auth/me
                String cookie = "accessToken=" + loginResponse.getAccessToken();
                ResponseEntity<Object> userInfoResponse = dummyJsonClient.getCurrentUser(cookie);
                
                if (userInfoResponse.getStatusCode() == HttpStatus.OK && userInfoResponse.getBody() != null) {
                    // Mapear la respuesta de DummyJSON a UserInfo
                    Object responseBody = userInfoResponse.getBody();
                    UserInfo userInfo = new UserInfo();
                    
                    if (responseBody instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> userMap = (Map<String, Object>) responseBody;
                        
                        userInfo.setId(String.valueOf(userMap.get("id")));
                        userInfo.setUsername((String) userMap.get("username"));
                        userInfo.setEmail((String) userMap.get("email"));
                        userInfo.setFirstName((String) userMap.get("firstName"));
                        userInfo.setLastName((String) userMap.get("lastName"));
                        userInfo.setGender((String) userMap.get("gender"));
                        userInfo.setImage((String) userMap.get("image"));
                    }
                    
                    // Registrar el login exitoso en la base de datos
                    LoginLog loginLog = new LoginLog(
                        userInfo.getUsername(),
                        LocalDateTime.now(),
                        loginResponse.getAccessToken(),
                        loginResponse.getRefreshToken()
                    );
                    loginLogRepository.save(loginLog);
                    
                    return ResponseEntity.ok(loginResponse);
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    public ResponseEntity<UserInfo> getCurrentUser(String accessToken) {
        try {
            String cookie = "accessToken=" + accessToken;
            ResponseEntity<Object> response = dummyJsonClient.getCurrentUser(cookie);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Mapear la respuesta de DummyJSON a UserInfo
                Object responseBody = response.getBody();
                UserInfo userInfo = new UserInfo();
                
                // Usar reflexión o casting para mapear los campos
                if (responseBody instanceof java.util.Map) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> userMap = (java.util.Map<String, Object>) responseBody;
                    
                    userInfo.setId(String.valueOf(userMap.get("id")));
                    userInfo.setUsername((String) userMap.get("username"));
                    userInfo.setEmail((String) userMap.get("email"));
                    userInfo.setFirstName((String) userMap.get("firstName"));
                    userInfo.setLastName((String) userMap.get("lastName"));
                    userInfo.setGender((String) userMap.get("gender"));
                    userInfo.setImage((String) userMap.get("image"));
                }
                
                return ResponseEntity.ok(userInfo);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
}
