package com.qiushui.qiu01picturebackend.controller;

import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceCategoryAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceSizeAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceTagAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.dto.space.analyze.SpaceUsageAnalyzeRequest;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceCategoryAnalyzeResponse;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceSizeAnalyzeResponse;
import com.qiushui.qiu01picturebackend.model.vo.space.analyze.SpaceTagAnalyzeResponse;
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
import java.util.List;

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

    /**
     * 空间使用分析
     *
     * @param spaceUsageAnalyzeRequest
     * @param request
     * @return
     */
    @PostMapping("/usage")
    public BaseResponse<SpaceUsageAnalyzeResponse> getSpaceUsageAnalyze(
            @RequestBody SpaceUsageAnalyzeRequest spaceUsageAnalyzeRequest,
            HttpServletRequest request) {

        ThrowUtils.throwIf(spaceUsageAnalyzeRequest == null, ErrorCode.PARAMS_ERROR);
        SpaceUsageAnalyzeResponse usageAnalyze =
                spaceAnalyzeService.getSpaceUsageAnalyze(spaceUsageAnalyzeRequest, userService.getLoginUser(request));

        return ResultUtils.success(usageAnalyze);
    }

    /**
     * 图片分类分析
     * @param spaceCategoryAnalyzeRequest
     * @param request
     * @return
     */
    @PostMapping("/category")
    public BaseResponse<List<SpaceCategoryAnalyzeResponse>> getSpaceCategoryAnalyze(
            @RequestBody SpaceCategoryAnalyzeRequest spaceCategoryAnalyzeRequest,
            HttpServletRequest request) {

        ThrowUtils.throwIf(spaceCategoryAnalyzeRequest == null, ErrorCode.PARAMS_ERROR);
        List<SpaceCategoryAnalyzeResponse> categoryAnalyze =
                spaceAnalyzeService.getSpaceCategoryAnalyze(spaceCategoryAnalyzeRequest, userService.getLoginUser(request));

        return ResultUtils.success(categoryAnalyze);
    }


    /**
     * 标签分析
     * @param spaceTagAnalyzeRequest
     * @param request
     * @return
     */
    @PostMapping("/tag")
    public BaseResponse<List<SpaceTagAnalyzeResponse>> getSpaceTagAnalyze(
            @RequestBody SpaceTagAnalyzeRequest spaceTagAnalyzeRequest,
            HttpServletRequest request) {

        ThrowUtils.throwIf(spaceTagAnalyzeRequest == null, ErrorCode.PARAMS_ERROR);
        List<SpaceTagAnalyzeResponse> tagAnalyze =
                spaceAnalyzeService.getSpaceTagAnalyze(spaceTagAnalyzeRequest, userService.getLoginUser(request));

        return ResultUtils.success(tagAnalyze);
    }

    /**
     * 图片大小分析
     * @param spaceSizeAnalyzeRequest
     * @param request
     * @return
     */
    @PostMapping("/size")
    public BaseResponse<List<SpaceSizeAnalyzeResponse>> getSpaceTagAnalyze(
            @RequestBody SpaceSizeAnalyzeRequest spaceSizeAnalyzeRequest,
            HttpServletRequest request) {

        ThrowUtils.throwIf(spaceSizeAnalyzeRequest == null, ErrorCode.PARAMS_ERROR);
        List<SpaceSizeAnalyzeResponse> sizeAnalyze =
                spaceAnalyzeService.getSpaceSizeAnalyze(spaceSizeAnalyzeRequest, userService.getLoginUser(request));

        return ResultUtils.success(sizeAnalyze);
    }
}
