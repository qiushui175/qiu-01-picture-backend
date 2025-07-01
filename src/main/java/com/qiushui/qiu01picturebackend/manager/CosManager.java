package com.qiushui.qiu01picturebackend.manager;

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
        putObjectRequest.setPicOperations(picOperations); // 配置处理器

        // 请求结果
        return cosClient.putObject(putObjectRequest);
    }
}
