package com.qiushui.qiu01picturebackend.model.dto.space;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceAddRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space
 * @Description 创建空间
 * @date 2025/7/10 12:48
 * @since 1.0
 */
@Data
public class SpaceAddRequest implements Serializable {

    private static final long serialVersionUID = -2060723628776938836L;

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通版 1-专业版 2-旗舰版
     */
    private Integer spaceLevel;

    /**
     * 空间类型, 默认0为私有空间；1为团队空间
     */
    private Integer spaceType;


}
