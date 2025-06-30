package com.qiushui.qiu01picturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author qiu
 * @version 1.0
 * @className UserVo
 * @packageName com.qiushui.qiu01picturebackend.model.vo
 * @Description 脱敏之后的用户数据，提供给用户查询
 * @date 2025/6/26 17:19
 * @since 1.0
 */
@Data
public class UserVO implements Serializable {
    private static final long serialVersionUID = 3903317244546091982L;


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

    /**
     * 创建时间
     */
    private Date createTime;
}
