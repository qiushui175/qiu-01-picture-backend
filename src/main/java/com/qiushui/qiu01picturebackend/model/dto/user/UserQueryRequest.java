package com.qiushui.qiu01picturebackend.model.dto.user;

import com.qiushui.qiu01picturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className UserQueryRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.user
 * @Description 查询用户
 * @date 2025/6/26 17:18
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    private static final long serialVersionUID = -4155405472026110528L;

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
