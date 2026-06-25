package com.support.mentalhealth.enumclass;

import lombok.Getter;

@Getter
public enum UserStatus {

    ACTIVE(1,"Active"),
    INACTIVE(0,"Inactive");

    private final Integer code;
    private final String description;

    UserStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static UserStatus fromCode(Integer code) {
        for (UserStatus status : UserStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid UserStatus code: " + code);
    }
}
