package com.qiushui.qiu01picturebackend.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

import static com.qiushui.qiu01picturebackend.utils.SpaceConstant.*;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceLevelEnum
 * @packageName com.qiushui.qiu01picturebackend.model.enums
 * @Description
 * @date 2025/7/10 13:06
 * @since 1.0
 */
@Getter
public enum SpaceLevelEnum {

    COMMON("普通版", 0, SPACE_COMMON_MAX_COUNT, SPACE_COMMON_MAX_SIZE),
    PROFESSIONAL("专业版", 1, SPACE_PROFESSIONAL_MAX_COUNT, SPACE_PROFESSIONAL_MAX_SIZE),
    FLAGSHIP("旗舰版", 2, SPACE_FLAGSHIP_MAX_COUNT, SPACE_FLAGSHIP_MAX_SIZE);

    private final String text;

    private final int value;

    private final long maxCount;

    private final long maxSize;

    SpaceLevelEnum(String text, int value, long maxCount, long maxSize) {
        this.text = text;
        this.value = value;
        this.maxCount = maxCount;
        this.maxSize = maxSize;
    }

    /**
     * 通用写法，通过值去寻找枚举对象
     *
     * @param value 值
     * @return
     */
    public static SpaceLevelEnum getEnumByValue(Integer value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (SpaceLevelEnum spaceLevelEnum : SpaceLevelEnum.values()) {
            if (spaceLevelEnum.value == value) {
                return spaceLevelEnum;
            }
        }
        return null;
    }
}
