package com.apitester.service;

import com.apitester.dto.request.LoginRequest;
import com.apitester.dto.request.RegisterRequest;
import com.apitester.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
