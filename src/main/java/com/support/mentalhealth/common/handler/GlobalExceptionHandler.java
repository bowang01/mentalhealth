package com.support.mentalhealth.common.handler;

import com.support.mentalhealth.common.Result;
import com.support.mentalhealth.common.ResultCode;
import com.support.mentalhealth.common.exception.BusinessException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // handle exceptions globally here, for example:
    // @ExceptionHandler(Exception.class)
    // public Result<String> handleException(Exception e) {
    //     return Result.error("500", e.getMessage(), null);
    // }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleException(MethodArgumentNotValidException e) {

        // Get the first error message from the exception
        String errorMessage = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error(ResultCode.PARAM_ERROR.getCode(), ResultCode.PARAM_ERROR.getMessage() , errorMessage);
    }

    //handle BusinessException
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage(), null);
    }
}
