package com.qiushui.qiu01picturebackend.model.dto.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className UserUpdateRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.user
 * @Description
 * @date 2025/6/26 17:16
 * @since 1.0
 */
@Data
public class UserUpdateRequest implements Serializable {


    private static final long serialVersionUID = 8737972802353515387L;

    /**
     * id
     */
    private Long id;

    /**
     * 账号
     */
    private String userAccount;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户简介
     */
    private String userProfile;

    /**
     * 用户角色：user/admin
     */
    private String userRole;
}
