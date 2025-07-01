package com.qiushui.qiu01picturebackend.controller;

import cn.hutool.core.util.ObjUtil;
import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureUploadRequest;
import com.qiushui.qiu01picturebackend.model.entity.User;
import com.qiushui.qiu01picturebackend.model.vo.PictureVO;
import com.qiushui.qiu01picturebackend.service.PictureService;
import com.qiushui.qiu01picturebackend.service.UserService;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import static com.qiushui.qiu01picturebackend.utils.UserConstant.ADMIN_ROLE_STR;

/**
 * @author qiu
 * @version 1.0
 * @className FileController
 * @packageName com.qiushui.qiu01picturebackend.controller
 * @Description
 * @date 2025/6/30 19:30
 * @since 1.0
 */
@RestController
@RequestMapping("/picture")
@Slf4j
public class PictureController {

    @Resource
    private UserService userService;

    @Resource
    private PictureService pictureService;

    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/upload")
    public BaseResponse<PictureVO> uploadPicture(@RequestPart("file") MultipartFile multipartFile,
                                                 PictureUploadRequest pictureUploadRequest,
                                                 HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(ObjUtil.hasNull(multipartFile, pictureUploadRequest, loginUser), ErrorCode.PARAMS_ERROR);
        PictureVO pictureVO = pictureService.uploadPicture(multipartFile, pictureUploadRequest.getId(), loginUser.getId());
        return ResultUtils.success(pictureVO);
    }
}
