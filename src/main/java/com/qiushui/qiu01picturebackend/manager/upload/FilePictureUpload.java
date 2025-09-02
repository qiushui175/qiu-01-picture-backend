package com.qiushui.qiu01picturebackend.manager.upload;

import cn.hutool.core.io.FileUtil;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_ALLOW_FORMAT_LIST;
import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_MAX_SIZE;

/**
 * @author qiu
 * @version 1.0
 * @className FilePictureUpload
 * @packageName com.qiushui.qiu01picturebackend.manager.upload
 * @Description
 * @date 2025/7/3 20:59
 * @since 1.0
 */
@Service
public class FilePictureUpload extends PictureUploadTemplate {
    @Override
    protected void validPicture(Object fileSource) {
        MultipartFile multipartFile = (MultipartFile) fileSource;
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR, "文件不能为空");

        // 1.校验文件大小
        long fileSize = multipartFile.getSize();
        ThrowUtils.throwIf(fileSize > PICTURE_MAX_SIZE, ErrorCode.PARAMS_ERROR, "文件太大");

        // 2.校验文件后缀
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        fileSuffix = fileSuffix.toLowerCase();
        ThrowUtils.throwIf(!PICTURE_ALLOW_FORMAT_LIST.contains(fileSuffix), ErrorCode.PARAMS_ERROR, "文件类型错误");
    }

    @Override
    protected String getOriginalFilename(Object fileSource) {
        MultipartFile multipartFile = (MultipartFile) fileSource;
        return multipartFile.getOriginalFilename();
    }

    @Override
    protected void transferToFile(Object fileSource, File toFile) {
        MultipartFile multipartFile = (MultipartFile) fileSource;
        try {
            multipartFile.transferTo(toFile);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "文件处理失败");
        }
    }
}
