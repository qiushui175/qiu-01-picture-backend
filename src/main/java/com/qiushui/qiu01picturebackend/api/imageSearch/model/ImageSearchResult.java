package com.qiushui.qiu01picturebackend.api.imageSearch.model;

import lombok.Data;

/**
 * @author qiu
 * @version 1.0
 * @className ImageSearchResult
 * @packageName com.qiushui.qiu01picturebackend.api.imageSearch.model
 * @Description
 * @date 2025/9/1 14:04
 * @since 1.0
 */
@Data
public class ImageSearchResult {
    /**
     * 缩略图地址
     */
    private String thumbUrl;

    /**
     * 来源地址
     */
    private String fromUrl;

    /**
     * 原始地址
     */
    private String objUrl;
}
