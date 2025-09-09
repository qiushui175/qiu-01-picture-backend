package com.qiushui.qiu01picturebackend.manager.auth;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserAuthConfig;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserRole;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceTypeEnum;
import com.qiushui.qiu01picturebackend.model.enums.SpaceUserRoleEnum;
import com.qiushui.qiu01picturebackend.service.SpaceUserService;
import com.qiushui.qiu01picturebackend.service.UserService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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

    @Resource
    private UserService userService;

    @Resource
    private SpaceUserService spaceUserService;

    public List<String> getPermissionList(Space space, User loginUser) {
        if (loginUser == null) {
            return new ArrayList<>();
        }
        // 管理员权限
        List<String> ADMIN_PERMISSIONS = getPermissionsByRole(SpaceUserRoleEnum.ADMIN.getValue());
        // 公共图库
        if (space == null) {
            if (userService.isAdmin(loginUser)) {
                return ADMIN_PERMISSIONS;
            }
            return Collections.singletonList(SpaceUserPermissionConstant.PICTURE_VIEW);
        }
        SpaceTypeEnum spaceTypeEnum = SpaceTypeEnum.getEnumByValue(space.getSpaceType());
        if (spaceTypeEnum == null) {
            return new ArrayList<>();
        }
        // 根据空间获取对应的权限
        switch (spaceTypeEnum) {
            case PRIVATE:
                // 私有空间，仅本人或管理员有所有权限
                if (space.getUserId().equals(loginUser.getId()) || userService.isAdmin(loginUser)) {
                    return ADMIN_PERMISSIONS;
                } else {
                    return new ArrayList<>();
                }
            case TEAM:
                // 团队空间，查询 SpaceUser 并获取角色和权限
                SpaceUser spaceUser = spaceUserService.lambdaQuery()
                        .eq(SpaceUser::getSpaceId, space.getId())
                        .eq(SpaceUser::getUserId, loginUser.getId())
                        .one();
                if (spaceUser == null) {
                    return new ArrayList<>();
                } else {
                    return getPermissionsByRole(spaceUser.getSpaceRole());
                }
        }
        return new ArrayList<>();
    }
}
