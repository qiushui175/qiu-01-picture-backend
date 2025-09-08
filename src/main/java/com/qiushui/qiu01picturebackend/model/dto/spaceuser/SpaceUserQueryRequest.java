package com.qiushui.qiu01picturebackend.model.dto.spaceuser;

import com.qiushui.qiu01picturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserQueryRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.spaceuser
 * @Description
 * @date 2025/7/10 12:54
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceUserQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = 2291689616610143887L;
    /**
     * id
     */
    private Long id;

    /**
     * 空间id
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
}
