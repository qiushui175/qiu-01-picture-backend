package com.qiushui.qiu01picturebackend.manager;

import cn.hutool.core.io.FileUtil;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.PicOperations;
import com.qiushui.qiu01picturebackend.config.CosClientConfig;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_THUMBNAIL_MIN_LENGTH;

/**
 * @author qiu
 * @version 1.0
 * @className CosManager
 * @packageName com.qiushui.qiu01picturebackend.manager
 * @Description
 * @date 2025/6/30 19:21
 * @since 1.0
 */
@Component
public class CosManager {
    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private COSClient cosClient;

    /**
     * 上传一个通用对象
     *
     * @param filePath 对象路径
     * @param file     文件
     * @return 存储结果类
     */
    public PutObjectResult putObject(String filePath, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), filePath, file);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 通过路径获取一个通用对象
     *
     * @param filePath 文件路径
     * @return 获取到的对象
     */
    public COSObject getObject(String filePath) {
        GetObjectRequest getObjectRequest = new GetObjectRequest(cosClientConfig.getBucket(), filePath);
        return cosClient.getObject(getObjectRequest);
    }

    /**
     * 存储一个图片对象并且获取其原始信息的处理流
     *
     * @param filePath 文件路径
     * @param file     文件
     * @return 结果对象
     */
    public PutObjectResult putPictureObject(String filePath, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), filePath, file);

        // 图片处理器
        PicOperations picOperations = new PicOperations();
        picOperations.setIsPicInfo(1); // 1表示返回原图信息

        // 图片处理的规则列表
        List<PicOperations.Rule> rules = new ArrayList<>();

        // 图片压缩
        String webpKey = FileUtil.mainName(filePath) + ".webp";
        PicOperations.Rule compressRule = new PicOperations.Rule();
        compressRule.setFileId(webpKey);
        compressRule.setBucket(cosClientConfig.getBucket());
        compressRule.setRule("imageMogr2/format/webp");
        rules.add(compressRule);

        // 缩略图处理，对小于阈值的图片不进行处理
        if(file.length() > PICTURE_THUMBNAIL_MIN_LENGTH){
            PicOperations.Rule thumbnailRule = new PicOperations.Rule();
            thumbnailRule.setFileId(FileUtil.mainName(filePath) + "_thumbnail." + FileUtil.getSuffix(filePath));
            thumbnailRule.setBucket(cosClientConfig.getBucket());
            thumbnailRule.setRule(String.format("imageMogr2/thumbnail/%sx%s", 512, 512));
            rules.add(thumbnailRule);
        }

        // 进行配置
        picOperations.setRules(rules);
        putObjectRequest.setPicOperations(picOperations); // 配置处理器
        // 请求结果
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 删除cos对象
     * @param filePath 文件路径
     */
    public void deleteObject(String filePath) {
        cosClient.deleteObject(cosClientConfig.getBucket(), filePath);
    }
}
