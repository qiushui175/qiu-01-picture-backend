package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.util.ObjUtil;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.UserRegisterRequest;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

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

    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest user){
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCode.PARAMS_ERROR);

        String userAccount = user.getUserAccount();
        String userPassword = user.getPassword();
        String userCheckPassword = user.getCheckPassword();

        long result = userService.userRegister(userAccount, userPassword, userCheckPassword);
        return ResultUtils.success(result);
    }
}
