package com.support.mentalhealth.service.impl;

import com.support.mentalhealth.common.ResultCode;
import com.support.mentalhealth.common.exception.BusinessException;
import com.support.mentalhealth.dto.request.LoginRequest;
import com.support.mentalhealth.dto.response.LoginResponse;
import com.support.mentalhealth.dto.response.UserInfoDTO;
import com.support.mentalhealth.entity.User;
import com.support.mentalhealth.repository.UserRepository;
import com.support.mentalhealth.service.UserService;
import com.support.mentalhealth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {

        //query user by username or email
        User user = userRepository.findByUsernameOrEmail(loginRequest.getUsername(), loginRequest.getUsername())
                .orElseThrow(() -> new BusinessException("User not found" + loginRequest.getUsername()));

        //check password
        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
           throw new BusinessException("Incorrect password");
        }
        //check if user is active
        if(!user.isActive()){
            throw new BusinessException("User is not active");
        }

        //generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        System.out.println("Generated JWT token: " + token);
        //convert user to login response
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(token);
        loginResponse.setRoleType(user.getUserType().toString());
        loginResponse.setUserInfo(UserInfoDTO.from(user));

        return loginResponse;
    }

    @Override
    public UserInfoDTO getCurrentUser(String userId) {
        // The userId is trusted: it comes from a token whose signature was already verified
        // by JwtAuthenticationFilter. We still re-load from the DB to return fresh data
        // (e.g. updated profile/status) rather than relying on stale claims inside the token.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ResultCode.USER_NOT_EXIST.getCode(),
                        ResultCode.USER_NOT_EXIST.getMessage()));

        return UserInfoDTO.from(user);
    }
}
