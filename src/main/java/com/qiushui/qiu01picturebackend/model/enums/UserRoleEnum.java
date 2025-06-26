package com.qiushui.qiu01picturebackend.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

/**
 * @author qiu
 * @version 1.0
 * @className UserRoleEnum
 * @packageName com.qiushui.qiu01picturebackend.model.enums
 * @Description
 * @date 2025/6/25 20:14
 * @since 1.0
 */

@Getter
public enum UserRoleEnum {
    USER("用户", "user"),
    ADMIN("管理员", "admin");


    private final String text;
    private final String value;

    UserRoleEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }


    /**
     * 通用写法，通过值去寻找枚举对象
     * @param value 值
     * @return
     */
    public static UserRoleEnum getEnumByValue(String value){
        if(ObjUtil.isEmpty(value)){
            return null;
        }
        for (UserRoleEnum userRoleEnum: UserRoleEnum.values()){
            if (userRoleEnum.value.equals(value)){
                return userRoleEnum;
            }
        }
        return null;
    }
}
