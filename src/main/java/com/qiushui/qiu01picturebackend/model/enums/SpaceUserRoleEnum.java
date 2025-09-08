package com.qiushui.qiu01picturebackend.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Data;
import lombok.Getter;

import static com.qiushui.qiu01picturebackend.utils.SpaceUserConstant.*;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserRoleEnum
 * @packageName com.qiushui.qiu01picturebackend.model.enums
 * @Description
 * @date 2025/9/8 11:41
 * @since 1.0
 */
@Getter
public enum SpaceUserRoleEnum {
    VIEWER("浏览者", SPACE_USER_VIEWER_STR),
    EDITOR("编辑者", SPACE_USER_EDITOR_STR),
    ADMIN("管理员", SPACE_USER_ADMIN_STR);


    private final String text;
    private final String value;

    SpaceUserRoleEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }


    /**
     * 通用写法，通过值去寻找枚举对象
     *
     * @param value 值
     * @return
     */
    public static SpaceUserRoleEnum getEnumByValue(String value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (SpaceUserRoleEnum spaceUserRoleEnum : SpaceUserRoleEnum.values()) {
            if (spaceUserRoleEnum.value.equals(value)) {
                return spaceUserRoleEnum;
            }
        }
        return null;
    }

}
