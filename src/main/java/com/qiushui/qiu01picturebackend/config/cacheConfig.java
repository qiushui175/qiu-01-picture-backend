package com.qiushui.qiu01picturebackend.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiushui.qiu01picturebackend.manager.cache.LocalCacheStringManager;
import com.qiushui.qiu01picturebackend.manager.cache.RedisStringManager;
import com.qiushui.qiu01picturebackend.model.dto.picture.PictureQueryRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_KEY_PREFIX_IN_REDIS;

/**
 * @author qiu
 * @version 1.0
 * @className cacheConfig
 * @packageName com.qiushui.qiu01picturebackend.config
 * @Description
 * @date 2025/7/8 12:53
 * @since 1.0
 */
@Configuration
public class cacheConfig {
    @Bean
    public RedisStringManager<PictureQueryRequest, Page> redisStringManagerForListPicture(){
        RedisStringManager<PictureQueryRequest, Page> redisStringManager =
                new RedisStringManager<>(PICTURE_KEY_PREFIX_IN_REDIS + "listPictureVOByPage:%s");
        return redisStringManager;
    }

    @Bean
    public LocalCacheStringManager<PictureQueryRequest, Page> localCacheStringManagerForListPicture(){
        LocalCacheStringManager<PictureQueryRequest, Page> localCacheStringManagerForListPicture =
                new LocalCacheStringManager<>("listPictureVOByPage:%s");
        return localCacheStringManagerForListPicture;
    }
}
