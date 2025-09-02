package com.qiushui.qiu01picturebackend.manager;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.ImageInfo;
import com.qiushui.qiu01picturebackend.config.CosClientConfig;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.model.dto.picture.UploadPictureResult;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.Date;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.*;

/**
 * @author qiu
 * @version 1.0
 * @className FileManager
 * @packageName com.qiushui.qiu01picturebackend.manager
 * @Description
 * @date 2025/7/1 15:27
 * @since 1.0
 */
@Service
@Slf4j
@Deprecated
public class FileManager {

    @Resource
    private CosManager cosManager;

    @Resource
    private CosClientConfig cosClientConfig;

    /**
     * 上传图片对象并且获取结果
     *
     * @param multipartFile    图片上传请求
     * @param uploadPathPrefix 文件路径前缀
     * @return 结果对象
     */
    public UploadPictureResult uploadPicture(MultipartFile multipartFile, String uploadPathPrefix) {
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR);

        // 校验图片
        validPicture(multipartFile);
        // 图片上传地址
        String picturePath = getFilePath(uploadPathPrefix, multipartFile.getOriginalFilename());

        // 将文件上传到cos并且得到结果
        File file = null;
        try {
            // 创建临时文件
            file = File.createTempFile(picturePath, null);
            // 将请求中的文件传输到本地临时文件
            multipartFile.transferTo(file);
            // 使用对象服务器存储
            PutObjectResult putObjectResult = cosManager.putPictureObject(picturePath, file);
            // 得到图片原始信息
            ImageInfo imageInfo = getImageInfoFromObjectResult(putObjectResult);

            // 封装结果
            int picWidth = imageInfo.getWidth();
            int picHeight = imageInfo.getHeight();
            String picFormat = imageInfo.getFormat();
            double picScale = NumberUtil.round(1.0 * picWidth / picHeight, 2).doubleValue();

            UploadPictureResult uploadPictureResult = new UploadPictureResult();
            uploadPictureResult.setUrl(cosClientConfig.getHost() + "/" + picturePath);
            // fixme 对这里获取名字的方式与结果有歧义
            uploadPictureResult.setName(FileUtil.mainName(multipartFile.getOriginalFilename()));
            uploadPictureResult.setPicSize(FileUtil.size(file));
            uploadPictureResult.setPicWidth(picWidth);
            uploadPictureResult.setPicHeight(picHeight);
            uploadPictureResult.setPicScale(picScale);
            uploadPictureResult.setPicFormat(picFormat);

            return uploadPictureResult;
        } catch (Exception e) {
            log.error("file upload error, file path = " + picturePath, e);
            ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            deleteTempFile(file);
        }
        return null;
    }

    /**
     * 解析结果对象得到图片信息
     *
     * @param putObjectResult 结果对象
     * @return 图片信息
     */
    public static ImageInfo getImageInfoFromObjectResult(PutObjectResult putObjectResult) {
        // 得到图片原始信息
        ImageInfo imageInfo = putObjectResult.getCiUploadResult().getOriginalInfo().getImageInfo();
        return imageInfo;
    }

    /**
     * 删除临时文件
     *
     * @param file 临时文件
     */
    public static void deleteTempFile(File file) {
        if (file != null) {
            // 删除本地临时文件
            boolean delete = file.delete();
            if (!delete) {
                log.error("file delete error, file path = {}", file.getAbsolutePath());
            }
        }
    }

    /**
     * 获取生成的文件路径
     *
     * @param uploadPathPrefix 文件前缀
     * @param originalFileName 原始文件名称
     * @return 生成后的文件路径
     */
    private String getFilePath(String uploadPathPrefix, String originalFileName) {

        String uuid = RandomUtil.randomString(PICTURE_FILENAME_RANDOM_LEN);
        String uploadFileName = String.format(
                "%s_%s.%s", DateUtil.formatDate(new Date()), uuid, FileUtil.getSuffix(originalFileName)
        );
        String uploadPath = String.format(
                "/%s/%s", uploadPathPrefix, uploadFileName
        );
        return uploadPath;
    }

    private void validPicture(MultipartFile multipartFile) {
        ThrowUtils.throwIf(multipartFile == null, ErrorCode.PARAMS_ERROR, "文件不能为空");

        // 1.校验文件大小
        long fileSize = multipartFile.getSize();
        ThrowUtils.throwIf(fileSize > PICTURE_MAX_SIZE, ErrorCode.PARAMS_ERROR, "文件太大");

        // 2.校验文件后缀
        String fileSuffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        ThrowUtils.throwIf(!PICTURE_ALLOW_FORMAT_LIST.contains(fileSuffix.toLowerCase()), ErrorCode.PARAMS_ERROR, "文件类型错误");
    }
}
