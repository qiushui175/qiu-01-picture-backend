package com.qiushui.qiu01picturebackend.model.dto.space;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceEditRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.space
 * @Description 提供给用户的编辑空间信息的接口
 * @date 2025/7/10 12:51
 * @since 1.0
 */
@Data
public class SpaceEditRequest implements Serializable {

    private static final long serialVersionUID = 6690534637893603157L;

    /**
     * 空间id
     */
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;
}
