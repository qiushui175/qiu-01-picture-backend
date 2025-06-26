package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.util.ObjUtil;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.UserLoginRequest;
import com.qiushui.qiu01picturebackend.model.dto.UserRegisterRequest;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.LoginUserVO;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import com.sun.org.apache.xpath.internal.operations.Bool;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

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
     * @param user 用户请求
     * @return 新用户id
     */
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest user){
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR);

        String userAccount = user.getUserAccount();
        String userPassword = user.getPassword();
        String userCheckPassword = user.getCheckPassword();

        long result = userService.userRegister(userAccount, userPassword, userCheckPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录
     * @param user 登录请求
     * @param request 登录会话
     * @return 登录后的用户信息
     */
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest user, HttpServletRequest request){
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR);

        String userAccount = user.getUserAccount();
        String userPassword = user.getPassword();

        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 获取当前登录的用户对象
     * @param request 请求
     * @return 用户对象
     */
    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVo(loginUser));
    }

    /**
     * 退出登录
     * @param request 请求
     * @return 是否成功
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request){
        boolean logoutState = userService.logout(request);
        return ResultUtils.success(logoutState);
    }
}
