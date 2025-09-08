package com.qiushui.qiu01picturebackend.manager.auth.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserPermission
 * @packageName com.qiushui.qiu01picturebackend.manager.auth.model
 * @Description
 * @date 2025/9/8 17:02
 * @since 1.0
 */
@Data
public class SpaceUserPermission implements Serializable {

    /**
     * 权限键
     */
    private String key;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限描述
     */
    private String description;

    private static final long serialVersionUID = 4625909502046016785L;

}
