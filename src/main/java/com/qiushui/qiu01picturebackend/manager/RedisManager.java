package com.qiushui.qiu01picturebackend.manager;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author qiu
 * @version 1.0
 * @className RedisManager
 * @packageName com.qiushui.qiu01picturebackend.manager
 * @Description
 * @date 2025/7/4 18:56
 * @since 1.0
 */
@Service
public class RedisManager {
    @Resource
    public StringRedisTemplate stringRedisTemplate;
}
