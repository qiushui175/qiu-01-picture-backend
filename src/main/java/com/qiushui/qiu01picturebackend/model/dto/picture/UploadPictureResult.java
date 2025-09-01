package com.qiushui.qiu01picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className UploadPictureResult
 * @packageName com.qiushui.qiu01picturebackend.model.dto.picture
 * @Description 作为图片上传的中间层结果
 * @date 2025/7/1 16:15
 * @since 1.0
 */
@Data
public class UploadPictureResult implements Serializable {
    private static final long serialVersionUID = 4298013557850952315L;

    /**
     * 图片地址
     */
    private String url;

    /**
     * 图片缩略图 url
     */
    private String thumbnailUrl;

    /**
     * 图片原图 url
     */
    private String rawUrl;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 图片体积
     */
    private Long picSize;

    /**
     * 图片宽度
     */
    private Integer picWidth;

    /**
     * 图片高度
     */
    private Integer picHeight;

    /**
     * 图片宽高比例
     */
    private Double picScale;

    /**
     * 图片格式
     */
    private String picFormat;

    /**
     * 图片主色调
     */
    private String picColor;
}
