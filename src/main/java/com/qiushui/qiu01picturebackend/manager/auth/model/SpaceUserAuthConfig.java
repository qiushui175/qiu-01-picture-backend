package com.qiushui.qiu01picturebackend.manager.auth.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserAuthConfig
 * @packageName com.qiushui.qiu01picturebackend.manager.auth.model
 * @Description
 * @date 2025/9/8 17:00
 * @since 1.0
 */
@Data
public class SpaceUserAuthConfig implements Serializable {

    /**
     * 权限列表
     */
    private List<SpaceUserPermission> permissions;

    /**
     * 角色列表
     */
    private List<SpaceUserRole> roles;

    private static final long serialVersionUID = 3699703913718378333L;
}