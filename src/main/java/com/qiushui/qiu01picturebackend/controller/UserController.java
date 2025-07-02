package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.DeleteRequest;
import com.qiushui.qiu01picturebackend.model.dto.user.*;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;
import com.qiushui.qiu01picturebackend.model.vo.UserVO;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.ADMIN_ROLE_STR;

/**
 * @author qiu
 * @version 1.0
 * @className UserController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/6/26 13:44
 * @since 1.0
 */
@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    /**
     * 用户注册
     *
     * @param user 用户请求
     * @return 新用户id
     */
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest user) {
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR);

        String userAccount = user.getUserAccount();
        String userPassword = user.getPassword();
        String userCheckPassword = user.getCheckPassword();

        long result = userService.userRegister(userAccount, userPassword, userCheckPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录
     *
     * @param user    登录请求
     * @param request 登录会话
     * @return 登录后的用户信息
     */
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest user, HttpServletRequest request) {
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR);

        String userAccount = user.getUserAccount();
        String userPassword = user.getPassword();

        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 获取当前登录的用户对象
     *
     * @param request 请求
     * @return 用户对象
     */
    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVo(loginUser));
    }

    /**
     * 退出登录
     *
     * @param request 请求
     * @return 是否成功
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        boolean logoutState = userService.logout(request);
        return ResultUtils.success(logoutState);
    }


    /**
     * 添加用户（需要管理员权限）
     *
     * @param userAddRequest 添加的用户
     * @return 添加后的用户id
     */
    @PostMapping("/add")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(userAddRequest), ErrorCode.PARAMS_ERROR);

        User user = new User();
        BeanUtil.copyProperties(userAddRequest, user);

        user = userService.addUser(user);

        return ResultUtils.success(user.getId());
    }

    /**
     * 通过id获取用户信息（需要管理员权限）
     *
     * @param id 用户id
     * @return 对应的用户信息
     */
    @GetMapping("/get")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<User> getUserById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        User user = userService.getById(id);
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(user);
    }

    /**
     * 通过id获取用户基本信息视图
     *
     * @param id 用户id
     * @return 基本信息视图
     */
    @GetMapping("/get/vo")
    public BaseResponse<UserVO> getUserVOById(long id) {
        BaseResponse<User> userById = this.getUserById(id);
        User data = userById.getData();
        return ResultUtils.success(userService.getUserVo(data));
    }

    /**
     * 删除用户接口（需要管理员权限）
     *
     * @param deleteRequest 用户id
     * @return 是否成功
     */
    @PostMapping("/delete")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Boolean> deleteUserById(DeleteRequest deleteRequest) {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        boolean res = userService.removeById(deleteRequest.getId());
        ThrowUtils.throwIf(!res, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 更新用户信息通过id
     *
     * @param userUpdateRequest 需要更新的用户信息
     * @return 是否成功
     */
    @PostMapping("/update")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(userUpdateRequest), ErrorCode.PARAMS_ERROR);
        User user = new User();
        BeanUtil.copyProperties(userUpdateRequest, user);
        userService.updateUserById(user);
        return ResultUtils.success(true);
    }

    /**
     * 通过查询条件去查询用户的数据并且分页
     *
     * @param userQueryRequest 查询条件
     * @return 查询到的分页结果
     */
    @PostMapping("/list/page/vo")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(ObjUtil.isNull(userQueryRequest), ErrorCode.PARAMS_ERROR);
        Page<UserVO> userVOPage = userService.listUserVOByPage(userQueryRequest);
        return ResultUtils.success(userVOPage);
    }
}
