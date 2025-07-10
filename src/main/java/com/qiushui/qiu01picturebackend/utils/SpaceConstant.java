package com.qiushui.qiu01picturebackend.utils;

/**
 * @author qiu
 * @version 1.0
 * @className SpaceConstant
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/7/10 13:09
 * @since 1.0
 */
public interface SpaceConstant {

    long SPACE_COMMON_MAX_COUNT = 100L;
    long SPACE_PROFESSIONAL_MAX_COUNT = 1000L;
    long SPACE_FLAGSHIP_MAX_COUNT = 10000L;

    /**
     * 1M大小
     */
    long ONE_M_SIZE = 1024L * 1024L;

    long SPACE_COMMON_MAX_SIZE = 100L * ONE_M_SIZE;
    long SPACE_PROFESSIONAL_MAX_SIZE = 1000L * ONE_M_SIZE;
    long SPACE_FLAGSHIP_MAX_SIZE = 10000L * ONE_M_SIZE;


}
