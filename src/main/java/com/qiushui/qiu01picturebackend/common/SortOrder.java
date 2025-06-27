package com.qiushui.qiu01picturebackend.common;

import cn.hutool.core.util.ObjUtil;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import lombok.Getter;

/**
 * @author qiu
 * @version 1.0
 * @className SortOrder
 * @packageName com.qiushui.qiu01picturebackend.common
 * @Description
 * @date 2025/6/24 22:14
 * @since 1.0
 */
@Getter
public enum SortOrder {
    ASC("ascend"),
    DESC("descend");

    private final String value;

    SortOrder(String value) {
        this.value = value;
    }

    public static SortOrder getEnumByValue(String value){
        if(ObjUtil.isEmpty(value)){
            return null;
        }
        for (SortOrder sortOrder: SortOrder.values()){
            if (sortOrder.value.equals(value)){
                return sortOrder;
            }
        }
        return null;
    }
}
