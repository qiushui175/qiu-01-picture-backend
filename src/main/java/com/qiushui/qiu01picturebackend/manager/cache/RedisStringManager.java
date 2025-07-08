package com.qiushui.qiu01picturebackend.manager.cache;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.qiushui.qiu01picturebackend.utils.PictureConstant.PICTURE_KEY_EXPIRE_IN_REDIS;

/**
 * @author qiu
 * @version 1.0
 * @className RedisManager
 * @packageName com.qiushui.qiu01picturebackend.manager.cache
 * @Description
 * @date 2025/7/7 14:50
 * @since 1.0
 */
@Service
public class RedisStringManager<DB_K, DB_V> extends CacheManagerTemplate<String, String, DB_K, DB_V> {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private String prefix = "";

    public RedisStringManager(String prefix) {
        this.prefix = prefix;
    }

    public RedisStringManager() {
    }

    @Override
    protected String buildCacheKey(DB_K DBK) {
        String strKey = JSONUtil.toJsonStr(DBK);
        String hashKey = DigestUtils.md5DigestAsHex(strKey.getBytes());
        String cacheKey = String.format(prefix, hashKey);
        return cacheKey;
    }

    @Override
    protected String getFromCache(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        return value;
    }

    @Override
    protected void putToCache(String key, DB_V value) {
        long cacheExpireTime = PICTURE_KEY_EXPIRE_IN_REDIS + RandomUtil.randomLong(0, PICTURE_KEY_EXPIRE_IN_REDIS);
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value), cacheExpireTime, TimeUnit.SECONDS);
    }

    @Override
    protected DB_V convertToResult(String value, Class<DB_V> beanClass) {
        if (value == null) {
            return null;
        }
        DB_V cachePage = JSONUtil.toBean(value, beanClass);
        return cachePage;
    }
}
