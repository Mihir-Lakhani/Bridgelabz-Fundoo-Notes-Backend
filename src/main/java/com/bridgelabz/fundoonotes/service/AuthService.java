package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.dto.LoginRequest;
import com.bridgelabz.fundoonotes.dto.RegisterRequest;

public interface AuthService {
    Long register(RegisterRequest request);
    String login(LoginRequest request);
}
