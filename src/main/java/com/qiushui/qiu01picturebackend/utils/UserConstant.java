package com.qiushui.qiu01picturebackend.utils;

/**
 * @author qiu
 * @version 1.0
 * @className ConstUtils
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/6/26 14:00
 * @since 1.0
 */
public interface UserConstant {
    /**
     * 最短用户名长度
     */
    int USER_ACCOUNT_MIN_LEN = 4;

    /**
     * 最短密码长度
     */
    int USER_PASSWORD_MIN_LEN = 8;

    /**
     * 密码盐值
     */
    String ENCRYPT_SALT = "zSsdDI15JEwe5qFqwefW";

    /**
     * 默认用户名前缀
     */
    String DEFAULT_USER_NAME_PREFIX = "用户";

    /**
     * 用户登录状态在session中的key
     */
    String USER_LOGIN_STATE_SESSION_KEY = "user_login_state";

    /**
     * 创建用户时的默认密码
     */
    String USER_DEFAULT_PASSWORD = "12345678";

    /**
     * 用户权限类别
     */
    String USER_ROLE_STR = "user";
    String ADMIN_ROLE_STR = "admin";
}
