package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.request.LoginRequest;
import com.resumeanalyzer.dto.request.RegisterRequest;
import com.resumeanalyzer.dto.response.JwtResponse;
import com.resumeanalyzer.dto.response.MessageResponse;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);
    MessageResponse register(RegisterRequest registerRequest);
}
