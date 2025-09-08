package com.qiushui.qiu01picturebackend.model.dto.spaceuser;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserEditRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.spaceuser
 * @Description
 * @date 2025/9/8 11:29
 * @since 1.0
 */
@Data
public class SpaceUserEditRequest implements Serializable {

    private static final long serialVersionUID = 3556825396016160822L;
    /**
     * id
     */
    private Long id;

    /**
     * 空间角色： viewer/editor/admin
     */
    private String spaceRole;

}