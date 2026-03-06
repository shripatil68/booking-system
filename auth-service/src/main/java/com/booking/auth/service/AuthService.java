package com.booking.auth.service;


import com.booking.auth.dto.LoginRequest;
import com.booking.auth.dto.LoginResponse;
import com.booking.auth.dto.RegisterRequest;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);
}