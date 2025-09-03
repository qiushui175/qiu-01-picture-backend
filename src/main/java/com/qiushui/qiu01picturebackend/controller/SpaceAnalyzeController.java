package com.qiushui.qiu01picturebackend.controller;

import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceUsageAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceUsageAnalyzeResponse;
import com.qiushui.qiu01picturebackend.service.SpaceAnalyzeService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceAnalyzeController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/9/3 16:50
 * @since 1.0
 */
@RestController()
@RequestMapping("/space/analyze")
@Slf4j
public class SpaceAnalyzeController {

    @Resource
    private SpaceAnalyzeService spaceAnalyzeService;

    @Resource
    private UserService userService;

    @PostMapping("/usage")
    public BaseResponse<SpaceUsageAnalyzeResponse> getSpaceUsageAnalyze(
            @RequestBody SpaceUsageAnalyzeRequest spaceUsageAnalyzeRequest,
            HttpServletRequest request) {

        ThrowUtils.throwIf(spaceUsageAnalyzeRequest == null, ErrorCode.PARAMS_ERROR);
        SpaceUsageAnalyzeResponse usageAnalyze =
                spaceAnalyzeService.getSpaceUsageAnalyze(spaceUsageAnalyzeRequest, userService.getLoginUser(request));

        return ResultUtils.success(usageAnalyze);
    }


}
