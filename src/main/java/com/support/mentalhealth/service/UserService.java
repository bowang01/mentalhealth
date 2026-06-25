package com.support.mentalhealth.service;

import com.support.mentalhealth.dto.request.LoginRequest;
import com.support.mentalhealth.dto.response.LoginResponse;

public interface UserService {

    LoginResponse login(LoginRequest loginRequest);
}
