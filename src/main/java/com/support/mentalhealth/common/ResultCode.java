package com.support.mentalhealth.common;

public enum ResultCode {


    SUCCESS("200", "Success"),
    ERROR("-1", "Error"),
    UNAUTHORIZED("401", "Unauthorized"),
    SYSTEM_ERROR("500", "System Error"),

    // 参数相关错误
    PARAM_ERROR("400", "parameter error"),
    PARAM_MISSING("4001", "parameter is missing"),
    PARAM_INVALID("4002", "parameter is invalid"),

    // 文件操作相关错误
    FILE_NOT_FOUND("5001", "file not found"),
    FILE_UPLOAD_FAILED("5002", "file upload failed"),
    FILE_DELETE_FAILED("5003", "file delete failed"),
    FILE_SIZE_EXCEEDED("5004", "file size exceeded"),
    FILE_TYPE_NOT_SUPPORTED("5005", "file type not supported"),
    FILE_NAME_INVALID("5006", "file name is invalid"),
    FILE_CONTENT_INVALID("5007", "file content is invalid"),
    FILE_SAVE_FAILED("5008", "file save failed"),

    // 业务相关错误
    BUSINESS_ERROR("6000", "business error"),
    ACCOUNT_SAME("6001", "account already exists"),
    USER_NOT_EXIST("6002", "user does not exist"),

    // token相关错误
    TOKEN_INVALID("A0230", "token not valid"),
    TOKEN_EXPIRED("A0230", "token expired"),
    TOKEN_BLOCKED("A0230", "token blocked"),
    TOKEN_ACCESS_FORBIDDEN("A0231", "token access forbidden"),
    AUTHORIZED_ERROR("A0300", "authorized error"),
    ACCESS_UNAUTHORIZED("A0301", "access unauthorized"),;

    private final String code;
    private final String message;

    ResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
