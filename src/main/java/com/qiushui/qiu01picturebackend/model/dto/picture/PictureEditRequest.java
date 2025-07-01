package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description 提供给用户的编辑接口
 * @date 2025/7/1 16:12
 * @since 1.0
 */
@Data
public class PictureEditRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 简介
     */
    private String introduction;

    /**
     * 分类
     */
    private String category;

    /**
     * 标签（JSON 数组）
     */
    private List<String> tags;

    private static final long serialVersionUID = 9053375742241677195L;
}
