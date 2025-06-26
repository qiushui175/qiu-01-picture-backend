package com.qiushui.qiu01picturebackend.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author qiu
 * @version 1.0
 * @className UserAuthCheck
 * @packageName com.qiushui.qiu01picturebackend.annotation
 * @Description
 * @date 2025/6/26 16:26
 * @since 1.0
 */
@Target(ElementType.METHOD) // 用于方法上
@Retention(RetentionPolicy.RUNTIME) // 在运行时也保存
public @interface UserAuthCheck {
    String needRole() default "";
}
