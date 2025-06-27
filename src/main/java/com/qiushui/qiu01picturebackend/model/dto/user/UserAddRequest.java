package com.qiushui.qiu01picturebackend.model.dto.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author qiu
 * @version 1.0
 * @className UserAddRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto.user
 * @Description 给管理员使用，用于创建用户
 * @date 2025/6/26 17:13
 * @since 1.0
 */
@Data
public class UserAddRequest implements Serializable {

    private static final long serialVersionUID = 5905618464323786449L;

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
