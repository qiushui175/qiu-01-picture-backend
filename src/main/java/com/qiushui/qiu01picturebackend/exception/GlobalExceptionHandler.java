package com.qiushui.qiu01picturebackend.exception;

import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author qiu
 * @version 1.0
 * @className GlobalExceptionHandler
 * @packageName com.qiushui.qiu01picturebackend.exception
 * @Description 基础请求类
 * @date 2025/6/24 22:00
 * @since 1.0
 */
@RestControllerAdvice // 环绕切面
@Slf4j
public class GlobalExceptionHandler {

    // 这个注解表示只要出现了这个异常就会返回这样的结果
    @ExceptionHandler(BusinessException.class)
    public BaseResponse<?> businessExceptionHandler(BusinessException e) {
        log.error(e.getMessage());
        if (e.getMessage() == null) e.printStackTrace();
        return ResultUtils.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public BaseResponse<?> businessExceptionHandler(RuntimeException e) {
        log.error(e.getMessage());
        if (e.getMessage() == null) e.printStackTrace();
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "[系统]运行错误");
    }

    @ExceptionHandler(Exception.class)
    public BaseResponse<?> businessExceptionHandler(Exception e) {
        log.error(e.getMessage());
        if (e.getMessage() == null) e.printStackTrace();
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "[系统]未知错误");
    }
}
