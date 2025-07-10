package com.qiushui.qiu01picturebackend.model.dto.space;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUpdateRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space
 * @Description 提供给管理员的编辑空间信息的接口，具有更高的控制权限
 * @date 2025/7/10 12:52
 * @since 1.0
 */
@Data
public class SpaceUpdateRequest implements Serializable {


    private static final long serialVersionUID = 2147077809809740610L;


    /**
     * 空间id
     */
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通版 1-专业版 2-旗舰版
     */
    private Integer spaceLevel;

    /**
     * 空间图片的最大总大小
     */
    private Long maxSize;

    /**
     * 空间图片的最大数量
     */
    private Long maxCount;
}



