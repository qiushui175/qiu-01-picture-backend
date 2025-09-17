package com.qiushui.qiu01picturebackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.auth.SpaceUserAuthManager;
import com.qiushui.qiu01picturebackend.manager.auth.annotation.SaSpacePictureCheckPermission;
import com.qiushui.qiu01picturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.qiushui.qiu01picturebackend.model.dto.DeleteRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceAddRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceEditRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceQueryRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.SpaceUpdateRequest;
import com.qiushui.qiu01picturebackend.model.entity.Space;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.enums.SpaceLevelEnum;
import com.qiushui.qiu01picturebackend.model.vo.SpaceVO;
import com.qiushui.qiu01picturebackend.service.SpaceService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import com.qiushui.qiu01picturebackend.model.dto.space.SpaceLevel;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.ADMIN_ROLE_STR;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/7/10 14:09
 * @since 1.0
 */
@RestController
@RequestMapping("/space")
@Slf4j
public class SpaceController {
    /**
     * 用户服务
     */
    @Resource
    private UserService userService;

    /**
     * 空间服务
     */
    @Resource
    private SpaceService spaceService;

    /**
     * 空间权限管理
     */
    @Resource
    private SpaceUserAuthManager spaceUserAuthManager;


    /**
     * 删除空间
     *
     * @param deleteRequest 删除请求
     * @param request       请求对象
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteSpace(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        Long spaceId = deleteRequest.getId();
        ThrowUtils.throwIf(deleteRequest == null || spaceId == null || spaceId <= 0, ErrorCode.PARAMS_ERROR);

        // 在这里进行权限校验
        boolean access = spaceService.hasHandleAuth(spaceId, userService.getLoginUser(request).getId());
        ThrowUtils.throwIf(!access, ErrorCode.NO_AUTH_ERROR);

        // 在这里进行删除
        boolean deleteRes = spaceService.removeById(spaceId);
        ThrowUtils.throwIf(!deleteRes, ErrorCode.OPERATION_ERROR);

        return ResultUtils.success(true);
    }

    /**
     * [管理员]更新空间参数
     *
     * @param updateRequest 更新请求
     * @return 是否成功
     */
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/update")
    public BaseResponse<Boolean> updateSpace(@RequestBody SpaceUpdateRequest updateRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(updateRequest == null || updateRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);

        // 转换参数
        Space space = new Space();
        BeanUtils.copyProperties(updateRequest, space);

        spaceService.updateSpace(space);

        return ResultUtils.success(true);
    }

    /**
     * [管理员]获取空间
     *
     * @param id 空间id
     * @return 空间对象
     */
    @GetMapping("/get")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Space> getSpaceById(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);

        Space space = spaceService.getById(id);
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR);

        return ResultUtils.success(space);
    }

    /**
     * 获取空间
     *
     * @param id      空间id
     * @param request 请求
     * @return 空间对象
     */
    @GetMapping("/get/vo")
    @SaSpacePictureCheckPermission(value = SpaceUserPermissionConstant.PICTURE_VIEW)
    public BaseResponse<SpaceVO> getSpaceVOById(Long id, HttpServletRequest request) {
        if (id == null) return ResultUtils.success(null);
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);

        // 在这里进行权限校验
        // 当前情况下管理员是有权限查看所有空间信息的
        User user = userService.getLoginUser(request);
//        boolean access = spaceService.hasHandleAuth(id, user.getId());
//        ThrowUtils.throwIf(!access, ErrorCode.NO_AUTH_ERROR);

        Space space = spaceService.getById(id);
        SpaceVO spaceVO = spaceService.getSpaceVO(space);
        spaceVO.setPermissionList(spaceUserAuthManager.getPermissionList(space, user));
        return ResultUtils.success(spaceVO);
    }


    /**
     * [管理员] 查询空间信息并分页
     *
     * @param spaceQueryRequest 查询条件
     * @return 查询到的分页
     */
    @PostMapping("/list/page")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Page<Space>> listSpaceByPage(@RequestBody SpaceQueryRequest spaceQueryRequest) {
        ThrowUtils.throwIf(spaceQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = spaceQueryRequest.getCurrent();
        long pageSize = spaceQueryRequest.getPageSize();

        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);
        Page<Space> pageForSpace = spaceService.page(new Page<>(currentPage, pageSize),
                spaceService.getLambdaQueryWrapper(spaceQueryRequest));

        return ResultUtils.success(pageForSpace);
    }


    /**
     * 查询空间信息并分页
     *
     * @param spaceQueryRequest 查询条件
     * @return 查询到的分页
     */
    @PostMapping("/list/page/vo")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Page<SpaceVO>> listSpaceVOByPage(@RequestBody SpaceQueryRequest spaceQueryRequest) {
        ThrowUtils.throwIf(spaceQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = spaceQueryRequest.getCurrent();
        long pageSize = spaceQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        // 限制爬虫
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR);


        Page<SpaceVO> spaceVOPage = spaceService.listSpaceVOByPage(spaceQueryRequest);

        return ResultUtils.success(spaceVOPage);
    }

    @PostMapping("/list_my/page/vo")
    public BaseResponse<Page<SpaceVO>> listMySpaceVOByPage(@RequestBody SpaceQueryRequest spaceQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(spaceQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long currentPage = spaceQueryRequest.getCurrent();
        long pageSize = spaceQueryRequest.getPageSize();
        ThrowUtils.throwIf(currentPage < 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        User user = userService.getLoginUser(request);
        ThrowUtils.throwIf(user == null || user.getId() < 0, ErrorCode.NO_AUTH_ERROR);
        spaceQueryRequest.setUserId(user.getId());


        Page<SpaceVO> spaceVOPage = spaceService.listSpaceVOByPage(spaceQueryRequest);

        return ResultUtils.success(spaceVOPage);
    }


    /**
     * 用户编辑空间的接口
     *
     * @param spaceEditRequestEditRequest 请求参数
     * @param request                     请求
     * @return 是否成功
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editSpace(@RequestBody SpaceEditRequest spaceEditRequestEditRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(spaceEditRequestEditRequest == null, ErrorCode.PARAMS_ERROR);

        // 权限校验
        User operator = userService.getLoginUser(request);
        boolean access = spaceService.hasHandleAuth(spaceEditRequestEditRequest.getId(), operator.getId());
        ThrowUtils.throwIf(!access, ErrorCode.NO_AUTH_ERROR);

        // 转换参数
        Space space = new Space();
        BeanUtils.copyProperties(spaceEditRequestEditRequest, space);


        spaceService.updateSpace(space);

        return ResultUtils.success(true);
    }

    /**
     * 用于创建空间
     * @param spaceAddRequest 创建空间请求
     * @param request 网络请求
     * @return 新建空间的id
     */
    @PostMapping("/add")
    public BaseResponse<Long> addSpace(@RequestBody SpaceAddRequest spaceAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(spaceAddRequest == null, ErrorCode.PARAMS_ERROR);

        long newId = spaceService.addSpace(spaceAddRequest, userService.getLoginUser(request).getId());
        return ResultUtils.success(newId);
    }


    @GetMapping("/list/level")
    public BaseResponse<List<SpaceLevel>> listSpaceLevel() {
        List<SpaceLevel> spaceLevelList = Arrays.stream(SpaceLevelEnum.values()) // 获取所有枚举
                .map(spaceLevelEnum -> new SpaceLevel(
                        spaceLevelEnum.getValue(),
                        spaceLevelEnum.getText(),
                        spaceLevelEnum.getMaxCount(),
                        spaceLevelEnum.getMaxSize()))
                .collect(Collectors.toList());
        return ResultUtils.success(spaceLevelList);
    }
}
