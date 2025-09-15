package com.qiushui.qiu01picturebackend.manager.auth;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.model.entity.Picture;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceTypeEnum;
import com.qiushui.qiu01picturebackend.model.enums.SpaceUserRoleEnum;
import com.qiushui.qiu01picturebackend.model.enums.UserRoleEnum;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.SpaceUserService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.USER_LOGIN_STATE_SESSION_KEY;

/**
 * @author qiu
 * @version 1.0
 * @className StpInterfaceImpl
 * @packageName com.qiushui.qiu01picturebackend.manager.auth
 * @Description
 * @date 2025/9/8 17:50
 * @since 1.0
 */
@Slf4j
@Component
public class StpInterfaceImpl implements StpInterface {

    // 默认是/api
    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Resource
    private SpaceUserAuthManager spaceUserAuthManager;

    @Resource
    private SpaceUserService spaceUserService;

    @Resource
    private PictureService pictureService;

    @Resource
    private SpaceService spaceService;

    @Resource
    private UserService userService;


//    /**
//     * 根据用户权限进行校验，细粒度校验
//     *
//     * @param loginId   登录id
//     * @param loginType 登录类型
//     * @return 用户所拥有的权限集合
//     */
//    @Override
//    public List<String> getPermissionList(Object loginId, String loginType) {
//
//        // 判断校验类型，当前只对空间业务进行校验
//        if (!StpKit.SPACE_TYPE.equals(loginType)) {
//            return Collections.emptyList();
//        }
//
//
//        // 获取权限列表
//        // 管理员权限
//        List<String> ADMIN_PERMISSIONS = spaceUserAuthManager.getPermissionsByRole(SpaceUserRoleEnum.ADMIN.getValue());
//
//        // 获取上下文对象
//        SpaceUserAuthContext spaceUserAuthContext = getSpaceAuthContextByRequest();
//
//        // 字段全空则为查询公共图库
//        if (isAllFieldsNull(spaceUserAuthContext)) {
//            // 给予全部的权限代表放行
//            return ADMIN_PERMISSIONS;
//        }
//
//        // 获取登录用户
//        User loginUser = (User) StpKit.SPACE.getSessionByLoginId(loginId).get(USER_LOGIN_STATE_SESSION_KEY);
//        if (loginUser == null) {
//            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "用户未登录");
//        }
//        if (UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole())) {
//            // 管理员放行
//            return ADMIN_PERMISSIONS;
//        }
//        Long userId = loginUser.getId();
//
//        // 从上下文对象中获取spaceUser
//        SpaceUser spaceUser = spaceUserAuthContext.getSpaceUser();
//
//        if (spaceUser == null) {
//            // 没有直接的权限记录，需要查询
//
//            // 如果有spaceUserId，可以直接查询记录
//            Long spaceUserId = spaceUserAuthContext.getSpaceUserId();
//            if (spaceUserId != null) {
//                spaceUser = spaceUserService.getById(spaceUserId);
//                ThrowUtils.throwIf(spaceUser == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应空间成员信息");
//                // 校验记录和登录用户是否对应
//                ThrowUtils.throwIf(!spaceUser.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);
//            } else {
//                // 也没有可以查找的spaceUserId，只能通过pictureId或者spaceId去推断
//                Long pictureId = spaceUserAuthContext.getPictureId();
//                if (pictureId == null) {
//                    // 没有图片对象，放行
//                    return ADMIN_PERMISSIONS;
//                }
//                Picture picture = pictureService.lambdaQuery()
//                        .eq(Picture::getId, pictureId)
//                        .select(Picture::getId, Picture::getUserId, Picture::getSpaceId)
//                        .one();
//                ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应图片");
//
//                // 校验图片权限
//                Long pictureSpaceId = picture.getSpaceId();
//                if (pictureSpaceId == null) {
//                    // 代表属于公共图库，仅本人和管理员可查看
//                    if (userId.equals(picture.getUserId())) {
//                        return ADMIN_PERMISSIONS;
//                    } else {
//                        // 否则只给予查看权限
//                        return Collections.singletonList(SpaceUserPermissionConstant.PICTURE_VIEW);
//                    }
//                } else {
//                    // 代表不是公共空间，则要进行进一步校验
//                    Space space = spaceService.getById(pictureSpaceId);
//                    ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应空间");
//
//                    // 判断是私有空间还是团队空间操作
//                    if (ObjUtil.equals(space.getSpaceType(), SpaceTypeEnum.PRIVATE.getValue())) {
//                        // 私有空间仅本人和管理员可查看
//                        if (userId.equals(picture.getUserId())) {
//                            return ADMIN_PERMISSIONS;
//                        } else {
//                            return Collections.emptyList();
//                        }
//                    } else {
//                        // 团队空间返回对应权限
//                        spaceUser = spaceUserService.lambdaQuery()
//                                .eq(SpaceUser::getSpaceId, space.getId())
//                                .eq(SpaceUser::getUserId, userId).one();
//                        if (spaceUser == null) {
//                            return Collections.emptyList();
//                        }
//                    }
//                }
//
//
//            }
//        }
//
//        if (spaceUser != null) {
//            // 已有团队成员信息
//            return spaceUserAuthManager.getPermissionsByRole(spaceUser.getSpaceRole());
//        }
//
//        return Collections.emptyList();
//    }


    /**
     * 根据用户权限进行校验，细粒度校验
     *
     * @param loginId   登录id
     * @param loginType 登录类型
     * @return 用户所拥有的权限集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 判断校验类型，当前只对空间业务进行校验
        if (!StpKit.SPACE_TYPE.equals(loginType)) {
            return Collections.emptyList();
        }

        // 获取管理员权限列表
        List<String> adminPermissions = spaceUserAuthManager.getPermissionsByRole(SpaceUserRoleEnum.ADMIN.getValue());
        SpaceUserAuthContext authContext = getSpaceAuthContextByRequest();

        // 情况1：上下文全空（查询公共图库）直接放行
        if (isAllFieldsNull(authContext)) {
            return adminPermissions;
        }

        // 情况2：验证登录状态
        User loginUser = (User) StpKit.SPACE.getSessionByLoginId(loginId).get(USER_LOGIN_STATE_SESSION_KEY);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "用户未登录");
        }

        // 情况3：系统管理员直接放行
        if (UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole())) {
            return adminPermissions;
        }

        Long userId = loginUser.getId();
        SpaceUser spaceUser = authContext.getSpaceUser();

        // 情况4：已有空间用户信息，直接返回对应权限
        if (spaceUser != null) {
            return spaceUserAuthManager.getPermissionsByRole(spaceUser.getSpaceRole());
        }

        // 情况5：无空间用户信息，尝试通过其他字段推断
        Long spaceUserId = authContext.getSpaceUserId();
        if (spaceUserId != null) {
            // 5.1 优先通过spaceUserId查询
            spaceUser = spaceUserService.getById(spaceUserId);
            ThrowUtils.throwIf(spaceUser == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应空间成员信息");
            ThrowUtils.throwIf(!spaceUser.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);
            return spaceUserAuthManager.getPermissionsByRole(spaceUser.getSpaceRole());
        }

        // 5.2 无spaceUserId，尝试通过pictureId推断
        Long pictureId = authContext.getPictureId();
        Space space;
        if (pictureId != null) {
            // 5.3 通过图片信息获取权限
            Picture picture = pictureService.lambdaQuery().eq(Picture::getId, pictureId).select(Picture::getId, Picture::getUserId, Picture::getSpaceId).one();
            ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应图片");

            Long pictureSpaceId = picture.getSpaceId();
            if (pictureSpaceId == null) {
                // 5.3.1 公共图库：本人有全部权限，其他人只有查看权限
                if (userId.equals(picture.getUserId())) {
                    return adminPermissions;
                } else {
                    return Collections.singletonList(SpaceUserPermissionConstant.PICTURE_VIEW);
                }
            }

            // 5.3.2 图片属于某个空间，校验空间权限
            space = spaceService.getById(pictureSpaceId);
            ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应空间");

            if (ObjUtil.equals(space.getSpaceType(), SpaceTypeEnum.PRIVATE.getValue())) {
                // 私有空间：仅本人可操作
                return userId.equals(picture.getUserId()) ? adminPermissions : Collections.emptyList();
            } else {
                // 团队空间：查询用户在该空间的角色
                spaceUser = spaceUserService.lambdaQuery().eq(SpaceUser::getSpaceId, space.getId())  // 修复原逻辑的bug
                        .eq(SpaceUser::getUserId, userId).one();
                if (spaceUser != null) return spaceUserAuthManager.getPermissionsByRole(spaceUser.getSpaceRole());
            }
        }


        // 情况6：通过空间id进行推断
        Long spaceId = authContext.getSpaceId();
        space = spaceService.getById(spaceId);
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "未找到对应空间");
        if (ObjUtil.equals(space.getSpaceType(), SpaceTypeEnum.PRIVATE.getValue())) {
            // 私有空间：仅本人可操作
            return userId.equals(space.getUserId()) ? adminPermissions : Collections.emptyList();
        } else {
            // 团队空间，查询所在团队里权限
            spaceUser = spaceUserService.lambdaQuery().eq(SpaceUser::getUserId, userId)
                    .eq(SpaceUser::getSpaceId, spaceId).one();
            if (spaceUser != null) return spaceUserAuthManager.getPermissionsByRole(spaceUser.getSpaceRole());
        }

        return Collections.emptyList();
    }


    private boolean isAllFieldsNull(Object object) {
        if (object == null) return true;

        return Arrays.stream(ReflectUtil.getFields(object.getClass())).map(field -> ReflectUtil.getFieldValue(object, field)).allMatch(ObjUtil::isEmpty);
    }


    @Autowired
    private ObjectMapper objectMapper;


    /**
     * 根据用户的角色进行权限校验（本项目不使用）
     *
     * @param loginId
     * @param loginType
     * @return
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    /**
     * 从请求中获取上下文参数
     *
     * @return 请求上下文信息
     */
    private SpaceUserAuthContext getSpaceAuthContextByRequest() {
        // 获取请求对象
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        // 获取请求类型
        String contentType = request.getHeader(Header.CONTENT_TYPE.getValue());
        // 创建上下文对象
        SpaceUserAuthContext authContext;

        // 获取请求参数
        if (ContentType.JSON.getValue().equals(contentType)) {
            // 注意这里获取的body其实是流的形式，读取一次之后无法重复读取，必须使用自定义的包装类才能重复读取
            String body = ServletUtil.getBody(request);
            log.info("request body str:" + body);

            // 配置转换选项：开启类型转换
//            CopyOptions options = CopyOptions.create()
//                    .setConverter((targetType, value) -> {
//                        // 对所有字段尝试自动类型转换
//                        return Convert.convert(targetType, value);
//                    });
//            authContext = BeanUtil.toBean(body, SpaceUserAuthContext.class, options);


            try {
                // 使用spring的转换解决id类型问题
                authContext = objectMapper.readValue(body, SpaceUserAuthContext.class);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        } else {
            Map<String, String> paramMap = ServletUtil.getParamMap(request);
            authContext = BeanUtil.toBean(paramMap, SpaceUserAuthContext.class);
        }

        // 根据请求路径来判断id字段的所属
        Long id = authContext.getId();
        if (ObjUtil.isNotNull(id)) {
            // 获取业务路径，例如: /api/picture/add?id=xxx
            String requestURI = request.getRequestURI();
            // 替换上下文内容 例如: /api/picture/add?id=xxx => picture/add?id=xxx
            String partURI = requestURI.replace(contextPath + "/", "");
            // 获取业务前缀，例如： picture/add?id=xxx 得到 picture
            String moduleName = StrUtil.subBefore(partURI, "/", false);

            switch (moduleName) {
                case "picture":
                    authContext.setPictureId(id);
                    break;
                case "spaceUser":
                    authContext.setSpaceUserId(id);
                    break;
                case "space":
                    authContext.setSpaceId(id);
                    break;
                default:
                    log.error("请求路径上下文获取失败");
                    log.error(moduleName);
                    new BusinessException(ErrorCode.OPERATION_ERROR, "未找到对应路径");
            }
        }

        return authContext;
    }
}
