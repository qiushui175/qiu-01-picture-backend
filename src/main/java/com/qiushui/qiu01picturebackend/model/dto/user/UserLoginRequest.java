package com.qiushui.qiu01picturebackend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qiu
 * @version 1.0
 * @className UserLoginRequest
 * @packageName com.qiushui.qiu01picturebackend.model.dto
 * @Description
 * @date 2025/6/26 15:10
 * @since 1.0
 */
@Data
public class UserLoginRequest implements Serializable {

    private static final long serialVersionUID = 5818657720188327264L;

    /**
     * 账户
     */
    private String userAccount;

    /**
     * 密码
     */
    private String password;

}
