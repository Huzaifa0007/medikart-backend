package com.medikart.service;

import com.medikart.dto.AuthResponse;
import com.medikart.dto.LoginRequest;
import com.medikart.dto.RegisterRequest;

public interface AuthService {

    String register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}