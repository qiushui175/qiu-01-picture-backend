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
     * 允许的文件类型
     */
    List<String> PICTURE_ALLOW_FORMAT_LIST_FOR_WEB = Arrays.asList("image/jpg", "image/jpeg", "image/png", "image/webp");

    /**
     * 文件名称随机值长度
     */
    int PICTURE_FILENAME_RANDOM_LEN = 16;

    /**
     * 项目图库总文件夹
     */
    String PICTURE_PROJECT_DIR = "qiu-picture";
    /**
     * 图库公共文件夹
     */
    String PICTURE_PUBLIC_DIR = "public";

    String PICTURE_PRIVATE_DIR = "space";

    /**
     * 校验图片时的url最大长度
     */
    int PICTURE_MAX_URL = 1024;

    /**
     * 校验图片时的简介最大长度
     */
    int PICTURE_MAX_INTRODUCTION = 1024;

    /**
     * 默认标签列表
     */
    List<String> PICTURE_TAG_LIST = Arrays.asList(
            "热门", "有趣", "生活", "高清", "艺术", "校园", "背景", "风景", "创意"
    );

    /**
     * 默认分类列表
     */
    List<String> PICTURE_CATEGORY_LIST = Arrays.asList(
            "模板", "电商", "表情包", "素材", "海报"
    );

    /**
     * 获取的最大批量条数
     */
    int PICTURE_BATCH_FETCH_COUNT = 30;

    /**
     * bing图片接口地址
     */
    String PICTURE_FETCH_URL_FOR_BING = "https://cn.bing.com/images/async?q=%s&mmasync=1";

    /**
     * redis中的key前缀
     */
    String PICTURE_KEY_PREFIX_IN_REDIS = "qiu:picture:";

    /**
     * 图片key过期的最小时间（秒）
     */
    long PICTURE_KEY_EXPIRE_IN_REDIS = 300L;

    long PICTURE_THUMBNAIL_MIN_LENGTH = 20L * 1024;

    /**
     * 颜色查找展示条目
     */
    int PICTURE_COLOR_SIMILARITY_COUNT = 12;

    /**
     * 相似性阈值，设置相似度阈值（0.7-0.9之间比较合适）
     */
    double PICTURE_COLOR_SIMILARITY_THRESHOLD = 0.6;
}
