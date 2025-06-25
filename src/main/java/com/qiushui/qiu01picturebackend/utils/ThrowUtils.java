package com.qiushui.qiu01picturebackend.utils;

import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;

/**
 * @author qiu
 * @version 1.0
 * @className ThrowUtils
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/6/24 21:31
 * @since 1.0
 */
public class ThrowUtils {
    /**
     * 条件成立抛出异常
     * @param condition 条件
     * @param runtimeException 异常
     */
    public static void throwIf(boolean condition, RuntimeException runtimeException){
        if(condition){
            throw runtimeException;
        }
    }

    /**
     * 条件成立抛出异常
     * @param condition 条件
     * @param errorCode 错误码
     */
    public static void throwIf(boolean condition, ErrorCode errorCode){
        throwIf(condition, new BusinessException(errorCode));
    }

    /**
     * 条件成立抛出异常
     * @param condition 条件
     * @param errorCode 错误码
     * @param message 错误信息
     */
    public static void throwIf(boolean condition, ErrorCode errorCode, String message){
        throwIf(condition, new BusinessException(errorCode, message));
    }
}
