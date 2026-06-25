package com.support.mentalhealth.service;

import com.support.mentalhealth.dto.request.LoginRequest;
import com.support.mentalhealth.dto.response.LoginResponse;
import com.support.mentalhealth.dto.response.UserInfoDTO;

public interface UserService {

    LoginResponse login(LoginRequest loginRequest);

    /**
     * Loads the profile of the currently authenticated user.
     *
     * @param userId the id taken from the verified token (the security context principal)
     * @return the user's public profile
     */
    UserInfoDTO getCurrentUser(String userId);
}
