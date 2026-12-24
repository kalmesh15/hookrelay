package com.hookrelay.auth.service;

import com.hookrelay.auth.dto.RegisterRequest;
import com.hookrelay.auth.dto.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest registerRequest);
}
