package com.support.mentalhealth.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.support.mentalhealth.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserInfoDTO {
    private String id;
    private String username;
    private String email;
    private String nickname;
    private String phone;
    private Integer gender;
    private String genderDisplayName;
    private Integer userType;
    private String userTypeDisplayName;
    private Integer status;
    private String statusDisplayName;
    private String displayName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+12")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+12")
    private LocalDateTime updatedAt;

    public static UserInfoDTO from(User user) {
        return UserInfoDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .gender(user.getGender())
                .genderDisplayName(genderDisplayName(user.getGender()))
                .userType(user.getUserType())
                .userTypeDisplayName(userTypeDisplayName(user.getUserType()))
                .status(user.getStatus())
                .statusDisplayName(statusDisplayName(user.getStatus()))
                .displayName(resolveDisplayName(user))
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }


    private static String genderDisplayName(Integer gender) {
        if (gender == null) {
            return "unknown";
        }
        switch (gender) {
            case 1:
                return "male";
            case 2:
                return "female";
            default:
                return "unknown";
        }

    }

    private static String userTypeDisplayName(Integer userType) {
        if (userType == null) return "Regular User";
        return userType == 2 ? "Administrator" : "Regular User";

    }

    private static String statusDisplayName(Integer status) {
        if (status == null) return "unknown";
        return status == 1 ? "Active" : "Inactive";
    }
    private static String resolveDisplayName(User user) {
        // nickname is not null and not blank, use nickname; otherwise, use username
        return (user.getNickname() != null && !user.getNickname().isBlank())
                ? user.getNickname()
                : user.getUsername();
    }
}
