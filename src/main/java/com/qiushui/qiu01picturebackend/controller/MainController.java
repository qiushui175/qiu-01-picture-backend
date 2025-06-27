package com.qiushui.qiu01picturebackend.controller;

import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.ADMIN_ROLE_STR;

/**
 * @author qiu
 * @version 1.0
 * @className MainController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/6/25 13:58
 * @since 1.0
 */
@RestController
@RequestMapping("/")
public class MainController {
    /**
     * 健康检查
     * @return
     */
    @GetMapping("/health")
    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    public BaseResponse<String> health(){
        return ResultUtils.success("ok");
    }
}
