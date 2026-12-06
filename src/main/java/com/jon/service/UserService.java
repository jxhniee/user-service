package com.jon.service;

import com.jon.model.LoginRequest;
import com.jon.model.LoginResponse;
import com.jon.model.RegisterRequest;
import com.jon.model.User;
import com.jon.model.UserPage;

public interface UserService {
    User register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserPage listUsers(int limit, String token);

    User getUserById(String id);

    User getProfile(String accessToken);
} 