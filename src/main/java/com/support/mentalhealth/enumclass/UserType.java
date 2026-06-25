package com.support.mentalhealth.enumclass;

public enum UserType {
    REGULAR(1, "Regular User"),
    ADMIN(2, "Administrator");

    private final Integer code;
    private final String description;

    UserType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static UserType fromCode(Integer code) {
        for (UserType type : UserType.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid UserType code: " + code);
    }
}
