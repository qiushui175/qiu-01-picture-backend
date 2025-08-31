package com.qiushui.qiu01picturebackend.model.dto.space;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author qiu
 * @version 1.0
 * @className Spa
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space
 * @Description
 * @date 2025/7/15 16:41
 * @since 1.0
 */
@Data
@AllArgsConstructor
public class SpaceLevel {

    private int value;

    private String text;

    private long maxCount;

    private long maxSize;
}

