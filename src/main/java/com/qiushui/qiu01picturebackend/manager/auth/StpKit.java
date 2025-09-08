package com.qiushui.qiu01picturebackend.manager.auth;

import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

/**
 * @author qiu
 * @version 1.0
 * @className StpKit
 * @packageName com.qiushui.qiu01picturebackend.manager.auth
 * @Description
 * @date 2025/9/8 17:32
 * @since 1.0
 */
@Component
public class StpKit {

    public static final String SPACE_TYPE = "space";

    /**
     * 默认的登录管理，暂时没用
     */
    public static final StpLogic DEFAULT = StpUtil.stpLogic;

    /**
     * 团队空间权限管理
     */
    public static final StpLogic SPACE = new StpLogic(SPACE_TYPE);
}
