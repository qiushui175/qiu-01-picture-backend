package com.qiushui.qiu01picturebackend.utils;

import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;

/**
 * @author qiu
 * @version 1.0
 * @className ResultUtils
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/6/24 21:44
 * @since 1.0
 */
public class ResultUtils {
    /**
     * 成功响应
     * @param data 数据
     * @return
     * @param <T>
     */
    public static <T> BaseResponse<T> success(T data){
        return new BaseResponse<>(0, data, "ok");
    }

    /**
     * 错误
     * @param errorCode 错误码
     * @return
     */
    public static BaseResponse<?> error(ErrorCode errorCode){
        return new BaseResponse<>(errorCode);
    }

    /**
     * 错误
     * @param errorCode 错误码
     * @param message 错误消息
     * @return
     */
    public static BaseResponse<?> error(ErrorCode errorCode, String message){
        return new BaseResponse<>(errorCode.getCode(), null, message);
    }

    /**
     * 错误
     * @param errorCode 错误码
     * @param message 错误消息
     * @return
     */
    public static BaseResponse<?> error(int errorCode, String message){
        return new BaseResponse<>(errorCode, null, message);
    }
}
