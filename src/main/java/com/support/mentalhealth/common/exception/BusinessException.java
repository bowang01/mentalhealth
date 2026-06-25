package com.support.mentalhealth.common.exception;


import com.support.mentalhealth.common.ResultCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private String code;
    private String message;

    public BusinessException(String message) {
        this.code = ResultCode.BUSINESS_ERROR.getCode();
        this.message = message;
    }
    public BusinessException(String code, String message) {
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
