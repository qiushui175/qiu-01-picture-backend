package com.qiushui.qiu01picturebackend.model.vo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author qiu
 * @version 1.0
 * @className LoginUserVO
 * @packageName com.qiushui.qiu01picturebackend.model.vo
 * @Description 已登录用户的数据脱敏类
 * @date 2025/6/26 14:38
 * @since 1.0
 */
@TableName(value ="user")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserVO implements Serializable {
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
     * 编辑时间
     */
    private Date editTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}