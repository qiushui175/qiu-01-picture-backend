package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.annotation.SaSpacePictureCheckPermission;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserDeleteRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserEditRequest;
import com.qiushui.qiu01picturebackend.model.dto.spaceuser.SpaceUserQueryRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.SpaceUser;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceUserRoleEnum;
import com.qiushui.qiu01picturebackend.model.vo.SpaceUserVO;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.SpaceUserService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceUserController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/9/8 15:14
 * @since 1.0
 */
@RestController
@RequestMapping("/spaceuser")
public class SpaceUserController {

    @Resource
    private SpaceUserService spaceUserService;

    @Resource
    private UserService userService;

    @Resource
    private SpaceService spaceService;

    /**
     * 添加
     *
     * @param spaceUserAddRequest
     * @return
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.SPACE_USER_MANAGE)
    @PostMapping("/add")
    public BaseResponse<Long> addSpaceUser(@RequestBody SpaceUserAddRequest spaceUserAddRequest) {
        ThrowUtils.throwIf(spaceUserAddRequest == null, ErrorCode.PARAMS_ERROR);
        long id = spaceUserService.addSpaceUser(spaceUserAddRequest);
        return ResultUtils.success(id);
    }

    /**
     * 删除
     *
     * @param spaceUserDeleteRequest
     * @return
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.SPACE_USER_MANAGE)
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteSpaceUser(@RequestBody SpaceUserDeleteRequest spaceUserDeleteRequest) {
        ThrowUtils.throwIf(spaceUserDeleteRequest == null, ErrorCode.PARAMS_ERROR);
        Long id = spaceUserDeleteRequest.getId();
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        SpaceUser spaceUser = spaceUserService.getById(id);
        ThrowUtils.throwIf(spaceUser == null, ErrorCode.NOT_FOUND_ERROR);

        // 在这里添加对无法删除空间创建者的校验
        Long userId = spaceUser.getUserId();
        Long spaceUserId = spaceService.getById(spaceUser.getSpaceId()).getUserId();
        ThrowUtils.throwIf(ObjUtil.equals(userId, spaceUserId), ErrorCode.NO_AUTH_ERROR, "无法删除空间创建者");

        boolean res = spaceUserService.removeById(id);
        ThrowUtils.throwIf(!res, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 获取
     *
     * @param spaceUserQueryRequest
     * @return
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.SPACE_USER_MANAGE)
    @PostMapping("/get")
    public BaseResponse<SpaceUser> getSpaceUser(@RequestBody SpaceUserQueryRequest spaceUserQueryRequest) {
        ThrowUtils.throwIf(spaceUserQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Long spaceId = spaceUserQueryRequest.getSpaceId();
        Long userId = spaceUserQueryRequest.getUserId();
        ThrowUtils.throwIf(ObjUtil.hasNull(spaceId, userId), ErrorCode.PARAMS_ERROR);

        SpaceUser one = spaceUserService.getOne(spaceUserService.getLambdaQueryWrapper(spaceUserQueryRequest));
        ThrowUtils.throwIf(one == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(one);
    }

    /**
     * 分页查询
     *
     * @param spaceUserQueryRequest
     * @return
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.SPACE_USER_MANAGE)
    @PostMapping("/list")
    public BaseResponse<Page<SpaceUserVO>> listSpaceUserVOByPage(@RequestBody SpaceUserQueryRequest spaceUserQueryRequest) {
        ThrowUtils.throwIf(spaceUserQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<SpaceUserVO> spaceUserVOPage = spaceUserService.listSpaceUserVOByPage(spaceUserQueryRequest);
        return ResultUtils.success(spaceUserVOPage);
    }

    /**
     * 编辑
     *
     * @param spaceUserEditRequest
     * @return
     */
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.SPACE_USER_MANAGE)
    @PostMapping("/edit")
    public BaseResponse<Boolean> editSpaceUser(@RequestBody SpaceUserEditRequest spaceUserEditRequest) {
        ThrowUtils.throwIf(spaceUserEditRequest == null || spaceUserEditRequest.getId() == null, ErrorCode.PARAMS_ERROR);

        SpaceUser spaceUser = new SpaceUser();
        BeanUtil.copyProperties(spaceUserEditRequest, spaceUser);
        spaceUserService.validSpaceUser(spaceUser, false);
        ThrowUtils.throwIf(spaceUserService.getById(spaceUser.getId()) == null, ErrorCode.NOT_FOUND_ERROR);

        // 操作数据库
        boolean result = spaceUserService.updateById(spaceUser);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 列出我的空间
     *
     * @param request
     * @return
     */
    @PostMapping("/list/my")
    public BaseResponse<Page<SpaceUserVO>> listMySpaceUserVOByPage(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);

        SpaceUserQueryRequest spaceUserQueryRequest = new SpaceUserQueryRequest();
        spaceUserQueryRequest.setPageSize(10000);
        spaceUserQueryRequest.setUserId(loginUser.getId());
        Page<SpaceUserVO> spaceUserVOPage = spaceUserService.listSpaceUserVOByPage(spaceUserQueryRequest);
        return ResultUtils.success(spaceUserVOPage);
    }
}
