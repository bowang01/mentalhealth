package com.support.mentalhealth.controller;

import com.support.mentalhealth.common.Result;
import com.support.mentalhealth.dto.request.LoginRequest;
import com.support.mentalhealth.dto.response.LoginResponse;
import com.support.mentalhealth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {

        LoginResponse loginResponse = userService.login(loginRequest);

        return Result.success(loginResponse);
    }


    //get current user info
    @GetMapping("/currentUser")
    public Result<LoginResponse> getCurrentUserInfo() {
        //get current user info from security context


        //return user info
        return null;
    }


}
