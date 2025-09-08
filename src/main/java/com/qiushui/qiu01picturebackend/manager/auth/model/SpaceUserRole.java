package com.qiushui.qiu01picturebackend.manager.auth.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserRole
 * @packageName com.qiushui.qiu01picturebackend.manager.auth.model
 * @Description
 * @date 2025/9/8 17:03
 * @since 1.0
 */
@Data
public class SpaceUserRole implements Serializable {

    /**
     * 角色键
     */
    private String key;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 权限键列表
     */
    private List<String> permissions;

    /**
     * 角色描述
     */
    private String description;

    private static final long serialVersionUID = -1743924615873538533L;
}
