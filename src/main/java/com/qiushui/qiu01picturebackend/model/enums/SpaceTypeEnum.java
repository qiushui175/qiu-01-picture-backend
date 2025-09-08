package com.qiushui.qiu01picturebackend.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Data;
import lombok.Getter;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceTypeEnum
 * @packageName com.qiushui.qiu01picturebackend.model.enums
 * @Description
 * @date 2025/9/8 11:00
 * @since 1.0
 */
@Getter
public enum SpaceTypeEnum {

    PRIVATE("私有空间", 0),
    TEAM("团队空间", 1);

    private final String text;

    private final int value;

    SpaceTypeEnum(String text, int value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 通用写法，通过值去寻找枚举对象
     *
     * @param value 值
     * @return
     */
    public static SpaceTypeEnum getEnumByValue(Integer value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (SpaceTypeEnum spaceTypeEnum : SpaceTypeEnum.values()) {
            if (spaceTypeEnum.value == value) {
                return spaceTypeEnum;
            }
        }
        return null;
    }
}
