package com.support.mentalhealth.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String roleType;
    private UserInfoDTO userInfo;
}
