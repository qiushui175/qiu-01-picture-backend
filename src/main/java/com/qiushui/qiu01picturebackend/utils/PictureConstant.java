package com.qiushui.qiu01picturebackend.utils;

import java.util.Arrays;
import java.util.List;

/**
 * @author qiu
 * @version 1.0
 * @className PictureConstant
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/7/1 15:53
 * @since 1.0
 */
public interface PictureConstant {
    /**
     * 1M大小
     */
    long ONE_M_SIZE = 1024 * 1024;
    /**
     * 最大文件大小
     */
    long PICTURE_MAX_SIZE = 2 * ONE_M_SIZE;

    /**
     * 允许的文件类型
     */
    List<String> PICTURE_ALLOW_FORMAT_LIST = Arrays.asList("jpg", "jpeg", "png", "webp");

    /**
     * 文件名称随机值长度
     */
    Integer PICTURE_FILENAME_RANDOM_LEN = 16;

    /**
     * 项目图库总文件夹
     */
    String PICTURE_PROJECT_DIR = "qiu-picture";
    /**
     * 图库公共文件夹
     */
    String PICTURE_PUBLIC_DIR = "public";
}
