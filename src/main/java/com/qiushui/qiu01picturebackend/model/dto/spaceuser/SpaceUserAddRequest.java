package com.qiushui.qiu01picturebackend.model.dto.spaceuser;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserAddRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.spaceuser
 * @Description
 * @date 2025/9/8 11:26
 * @since 1.0
 */
@Data
public class SpaceUserAddRequest implements Serializable {

    /**
     * 空间成员id
     */
    private Long spaceId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 空间角色： viewer/editor/admin
     */
    private String spaceRole;

    private static final long serialVersionUID = -8779963649689632754L;
}
