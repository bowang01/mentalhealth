package com.support.mentalhealth.controller;

import com.support.mentalhealth.common.Result;
import com.support.mentalhealth.dto.request.LoginRequest;
import com.support.mentalhealth.dto.response.LoginResponse;
import com.support.mentalhealth.dto.response.UserInfoDTO;
import com.support.mentalhealth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = userService.login(loginRequest);
        return Result.success(loginResponse);
    }

    /**
     * Returns the profile of the user that owns the current token.
     *
     * <p>No manual token parsing is needed here: {@code JwtAuthenticationFilter} already
     * verified the token and stored the user id as the security-context principal.
     * {@code @AuthenticationPrincipal} injects that principal (the user id) directly.</p>
     */
    @GetMapping("/currentUser")
    public Result<UserInfoDTO> getCurrentUserInfo(@AuthenticationPrincipal String userId) {
        return Result.success(userService.getCurrentUser(userId));
    }
}
