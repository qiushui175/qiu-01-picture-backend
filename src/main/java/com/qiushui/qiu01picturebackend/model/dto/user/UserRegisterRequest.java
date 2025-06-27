package com.qiushui.qiu01picturebackend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className UserRegisterRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto
 * @Description
 * @date 2025/6/25 20:28
 * @since 1.0
 */
@Data
public class UserRegisterRequest implements Serializable {

    private static final long serialVersionUID = 1779725507471400206L;

    /**
     * 账户
     */
    private String userAccount;

    /**
     * 密码
     */
    private String password;

    /**
     * 确认密码
     */
    private String checkPassword;
}
