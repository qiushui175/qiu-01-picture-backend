package com.qiushui.qiu01picturebackend.manager.auth;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserAuthConfig;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserRole;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserAuthManager
 * @packageName com.qiushui.qiu01picturebackend.manager.auth
 * @Description
 * @date 2025/9/8 17:05
 * @since 1.0
 */
@Component
public class SpaceUserAuthManager {

    public static final SpaceUserAuthConfig SPACE_USER_AUTH_CONFIG;

    static {
        // 在项目启动时加载配置
        String json = ResourceUtil.readUtf8Str("biz/spaceUserAuthConfig.json");
        SPACE_USER_AUTH_CONFIG = JSONUtil.toBean(json, SpaceUserAuthConfig.class);
    }


    /**
     * 通过spaceUserRole字符串得到权限列表
     * @param spaceUserRole 角色
     * @return 权限列表
     */
    public List<String> getPermissionsByRole(String spaceUserRole){
        if (StrUtil.isBlank(spaceUserRole)){
            return new ArrayList<>();
        }

        SpaceUserRole role = SPACE_USER_AUTH_CONFIG.getRoles()
                .stream()
                .filter(r -> r.getKey().equals(spaceUserRole))
                .findFirst()
                .orElse(null);

        if (role == null){
            return Collections.emptyList();
        }

        return role.getPermissions();
    }
}
