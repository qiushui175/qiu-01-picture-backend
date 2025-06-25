package com.qiushui.qiu01picturebackend.common;

import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className BaseResponse
 * @packageName com.qiushui.qiu01picturebackend.common
 * @Description
 * @date 2025/6/24 21:40
 * @since 1.0
 */
@Data
public class BaseResponse<T> implements Serializable {
    private int code;
    private T data;
    private String message;

    public BaseResponse(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    public BaseResponse(int code, T data) {
        this(code, data, "");
    }

    public BaseResponse(ErrorCode errorCode){
        this(errorCode.getCode(), null, errorCode.getMessage());
    }
}