package com.qiushui.qiu01picturebackend.model.dto.space;

import com.qiushui.qiu01picturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceQueryRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space
 * @Description
 * @date 2025/7/10 12:54
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = -1441218173819203350L;

    /**
     * 空间id
     */
    private Long id;

    /**
     * 所属用户id
     */
    private Long userId;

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
