package com.qiushui.qiu01picturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureTagCategory
 * @packageName com.qiushui.qiu01picturebackend.model.vo
 * @Description
 * @date 2025/7/1 21:44
 * @since 1.0
 */
@Data
public class PictureTagCategory implements Serializable {
    private static final long serialVersionUID = 2842893258005805531L;

    /**
     * 标签列表
     */
    private List<String> tagList;

    /**
     * 分类列表
     */
    private List<String> categoryList;
}
