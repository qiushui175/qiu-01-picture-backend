package com.qiushui.qiu01picturebackend.controller;

import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.COSObjectInputStream;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.utils.IOUtils;
import com.qiushui.qiu01picturebackend.annotation.UserAuthCheck;
import com.qiushui.qiu01picturebackend.common.BaseResponse;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.CosManager;
import com.qiushui.qiu01picturebackend.utils.ResultUtils;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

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
@RequestMapping("/file")
@Slf4j
public class FileController {

    @Resource
    private CosManager cosManager;

    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @PostMapping("/test/upload")
    public BaseResponse<String> uploadTest(@RequestPart("file") MultipartFile multipartFile) {
        // 文件目录
        String fileName = multipartFile.getOriginalFilename();
        String filePath = String.format("/test/%s", fileName);
        File file = null;
        try {
            // 创建临时文件
            file = File.createTempFile(filePath, null);
            // 将请求中的文件传输到本地临时文件
            multipartFile.transferTo(file);
            // 使用对象服务器存储
            PutObjectResult putObjectResult = cosManager.putObject(filePath, file);

            // 返回可访问地址
            return ResultUtils.success(filePath);
        } catch (Exception e) {
            log.error("file upload error, file path = " + filePath, e);
            ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            if (file != null) {
                // 删除本地临时文件
                boolean delete = file.delete();
                if (!delete) {
                    log.error("file delete error, file path = {}", filePath);
                }
            }
        }
        return null;
    }


    @UserAuthCheck(needRole = ADMIN_ROLE_STR)
    @GetMapping("/test/download")
    public void downloadTest(String filePath, HttpServletResponse response) {
        COSObject object = cosManager.getObject(filePath);
        COSObjectInputStream cosObjectInputStream = object.getObjectContent();
        byte[] bytes = new byte[0];
        try {
            bytes = IOUtils.toByteArray(cosObjectInputStream);
        } catch (IOException e) {
            log.error("except error", e);
            ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR);
        } finally {
            if (cosObjectInputStream != null) {
                try {
                    cosObjectInputStream.close();
                } catch (IOException e) {
                    log.error("except error", e);
                    ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR);
                }
            }
        }

        // 设置响应头
        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + filePath);

        // 写入响应
        try {
            response.getOutputStream().write(bytes);
            response.getOutputStream().flush();
        } catch (IOException e) {
            log.error("except error", e);
            ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR);
        }
    }
}
