package com.qiushui.qiu01picturebackend.exception;

import lombok.Getter;

/**
 * @author qiu
 * @version 1.0
 * @className BusinessException
 * @packageName com.qiushui.qiu01picturebackend.exception
 * @Description
 * @date 2025/6/24 21:25
 * @since 1.0
 */
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(int code, String message){
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode){
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String message){
        super(message);
        this.code = errorCode.getCode();
    }
}
