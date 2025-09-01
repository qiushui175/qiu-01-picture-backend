package com.qiushui.qiu01picturebackend.manager.upload;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.CIObject;
import com.qcloud.cos.model.ciModel.persistence.ImageInfo;
import com.qiushui.qiu01picturebackend.config.CosClientConfig;
import com.qiushui.qiu01picturebackend.exception.ErrorCode;
import com.qiushui.qiu01picturebackend.manager.CosManager;
import com.qiushui.qiu01picturebackend.model.dto.picture.UploadPictureResult;
import com.qiushui.qiu01picturebackend.utils.ThrowUtils;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.io.File;
import java.util.Date;
import java.util.List;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_FILENAME_RANDOM_LEN;

/**
 * @author qiu
 * @version 1.0
 * @className PictureUploadTemplete
 * @packageName com.qiushui.qiu01picturebackend.manager.upload
 * @Description
 * @date 2025/7/3 20:43
 * @since 1.0
 */
@Slf4j
public abstract class PictureUploadTemplate {

    @Resource
    private CosManager cosManager;

    @Resource
    private CosClientConfig cosClientConfig;

    /**
     * 上传图片对象并且获取结果
     *
     * @param fileSource       图片上传请求
     * @param uploadPathPrefix 文件路径前缀
     * @param setDefaultName   文件名称，为空的话可以自动生成
     * @return 结果对象
     */
    public UploadPictureResult uploadPicture(Object fileSource, String uploadPathPrefix, String setDefaultName) {
        ThrowUtils.throwIf(fileSource == null, ErrorCode.PARAMS_ERROR);

        // 校验图片
        validPicture(fileSource);
        // 图片上传地址
        String originalFilename = null;
        if(StrUtil.isNotBlank(setDefaultName)){
            String fileSourceStr = (String) fileSource;
            int lastIndex = fileSourceStr.lastIndexOf(".");
            originalFilename = setDefaultName + fileSourceStr.substring(lastIndex);
        }else {
            originalFilename = getOriginalFilename(fileSource);
        }
        String picturePath = getFilePath(uploadPathPrefix, originalFilename);

        // 将文件上传到cos并且得到结果
        File file = null;
        try {
            // 创建临时文件
            file = File.createTempFile(picturePath, null);
            // 将请求中的文件传输到本地临时文件
            transferToFile(fileSource, file);
            // 使用对象服务器存储
            PutObjectResult putObjectResult = cosManager.putPictureObject(picturePath, file);
            // 得到图片原始信息
            ImageInfo imageInfo = getImageInfoFromObjectResult(putObjectResult);

            // 获取处理后的结果
            List<CIObject> objectList = getProcessObjectList(putObjectResult);
            if (CollUtil.isNotEmpty(objectList)) {
                CIObject compressObject = objectList.get(0);
                CIObject thumbnailObject = compressObject;
                if (objectList.size() > 1) {
                    thumbnailObject = objectList.get(1);
                }
                if (compressObject != null) {
                    return getUploadPictureResultFromImageInfo(imageInfo, compressObject,
                            thumbnailObject, picturePath, originalFilename, FileUtil.size(file));
                }
            }

            // 封装信息
            UploadPictureResult uploadPictureResult = getUploadPictureResultFromImageInfo(imageInfo,
                    picturePath, originalFilename, FileUtil.size(file));

            return uploadPictureResult;
        } catch (Exception e) {
            log.error("file upload error, file path = " + picturePath, e);
            ThrowUtils.throwIf(true, ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            deleteTempFile(file);
        }
        return null;
    }

    private List<CIObject> getProcessObjectList(PutObjectResult putObjectResult) {
        return putObjectResult.getCiUploadResult().getProcessResults().getObjectList();
    }

    /**
     * 对文件进行校验
     *
     * @param fileSource 文件源
     */
    protected abstract void validPicture(Object fileSource);

    /**
     * 获取文件的原始名称
     *
     * @param fileSource 文件源
     * @return 文件的原始名称
     */
    protected abstract String getOriginalFilename(Object fileSource);

    /**
     * 将文件存储到指定对象中
     *
     * @param fileSource 文件源
     * @param toFile     指定的文件
     */
    protected abstract void transferToFile(Object fileSource, File toFile);


    private UploadPictureResult getUploadPictureResultFromImageInfo(ImageInfo imageInfo, CIObject compressObject,
                                                                    CIObject thumbnailObject, String picturePath,
                                                                    String originalFilename, Long originalFileSize
    ) {
        // 封装结果
        int picWidth = imageInfo.getWidth();
        int picHeight = imageInfo.getHeight();
        String picFormat = imageInfo.getFormat();
        double picScale = NumberUtil.round(1.0 * picWidth / picHeight, 2).doubleValue();

        UploadPictureResult uploadPictureResult = new UploadPictureResult();
        uploadPictureResult.setUrl(cosClientConfig.getHost() + "/" + compressObject.getKey());
        // fixme 对这里获取名字的方式与结果有歧义
        uploadPictureResult.setName(FileUtil.mainName(originalFilename));
//        uploadPictureResult.setPicSize(compressObject.getSize().longValue());
        uploadPictureResult.setPicSize(originalFileSize);
        uploadPictureResult.setPicWidth(picWidth);
        uploadPictureResult.setPicHeight(picHeight);
        uploadPictureResult.setPicScale(picScale);
        uploadPictureResult.setPicFormat(picFormat);

        // 添加缩略图url
        uploadPictureResult.setThumbnailUrl(cosClientConfig.getHost() + "/" + thumbnailObject.getKey());

        // 添加原图url
        uploadPictureResult.setRawUrl(cosClientConfig.getHost() + "/" + picturePath);

        // 添加图片主色调
        uploadPictureResult.setPicColor(imageInfo.getAve());

        return uploadPictureResult;
    }

    private UploadPictureResult getUploadPictureResultFromImageInfo(ImageInfo imageInfo, String picturePath, String originalFilename, Long fileSize) {
        // 封装结果
        int picWidth = imageInfo.getWidth();
        int picHeight = imageInfo.getHeight();
        String picFormat = imageInfo.getFormat();
        double picScale = NumberUtil.round(1.0 * picWidth / picHeight, 2).doubleValue();

        UploadPictureResult uploadPictureResult = new UploadPictureResult();
        uploadPictureResult.setUrl(cosClientConfig.getHost() + "/" + picturePath);
        // fixme 对这里获取名字的方式与结果有歧义
        uploadPictureResult.setName(FileUtil.mainName(originalFilename));
        uploadPictureResult.setPicSize(fileSize);
        uploadPictureResult.setPicWidth(picWidth);
        uploadPictureResult.setPicHeight(picHeight);
        uploadPictureResult.setPicScale(picScale);
        uploadPictureResult.setPicFormat(picFormat);

        // 添加图片主色调
        uploadPictureResult.setPicColor(imageInfo.getAve());

        return uploadPictureResult;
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

}
