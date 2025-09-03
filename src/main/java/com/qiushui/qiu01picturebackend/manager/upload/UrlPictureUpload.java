package com.qiushui.qiu01picturebackend.manager.upload;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.qiushui.qiu01picturebackend.exception.BusinessException;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_ALLOW_FORMAT_LIST_FOR_WEB;
import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_MAX_SIZE;

/**
 * @author qiu
 * @version 1.0
 * @className UrlPictureUpload
 * @packageName com.qiushui.qiu01picturebackend.manager.upload
 * @Description
 * @date 2025/7/3 21:02
 * @since 1.0
 */
@Service
public class UrlPictureUpload extends PictureUploadTemplate {
    @Override
    protected void validPicture(Object fileSource) {
        String fileUrl = (String) fileSource;
        // 1. 校验非空
        ThrowUtils.throwIf(StrUtil.isBlank(fileUrl), ErrorCode.PARAMS_ERROR, "文件地址错误");
        // 2. 校验URL格式
        try {
            new URL(fileUrl);
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件地址格式错误");
        }
        // 3. 校验协议
        ThrowUtils.throwIf(
                !fileUrl.startsWith("http://") && !fileUrl.startsWith("https://"),
                ErrorCode.PARAMS_ERROR, "仅支持 HTTP 或 HTTPS 请求"
        );
        // 4. 发送head请求
        HttpResponse httpResponse = null;
        try {
            httpResponse = HttpUtil.createRequest(Method.HEAD, fileUrl).execute();
            if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
                // 如果不支持这种校验的话则不再进行下去
                // fixme 注意，简单跳过可能导致上传的文件大小异常和格式异常，有风险
                return;
            }
            // 如果支持的话
            // 校验类型
            String contentType = httpResponse.header("Content-Type");
            if (StrUtil.isNotBlank(contentType)) {
                ThrowUtils.throwIf(!PICTURE_ALLOW_FORMAT_LIST_FOR_WEB.contains(contentType.toLowerCase()), ErrorCode.PARAMS_ERROR, "文件类型错误");
            }
            // 校验大小
            String contentLengthStr = httpResponse.header("Content-Length");
            if (StrUtil.isNotBlank(contentLengthStr)) {
                try {
                    long fileSize = Long.parseLong(contentLengthStr);
                    ThrowUtils.throwIf(fileSize > PICTURE_MAX_SIZE, ErrorCode.PARAMS_ERROR, "文件太大");
                } catch (Exception e) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件大小异常");
                }
            }
        } finally {
            if (httpResponse != null) {
                httpResponse.close();
            }
        }
    }

    @Override
    protected String getOriginalFilename(Object fileSource) {
        String fileUrl = (String) fileSource;
        return FileUtil.mainName(fileUrl);
    }

    @Override
    protected void transferToFile(Object fileSource, File toFile) {
        String fileUrl = (String) fileSource;
        HttpUtil.downloadFile(fileUrl, toFile);
    }
}
