package com.qiushui.qiu01picturebackend.manager.cache;

import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.Duration;

/**
 * @author qiu
 * @version 1.0
 * @className LocalCacheStringManager
 * @packageName com.qiushui.qiu01picturebackend.manager.cache
 * @Description
 * @date 2025/7/8 13:18
 * @since 1.0
 */
@Service
public class LocalCacheStringManager<DB_K, DB_V> extends CacheManagerTemplate<String, String, DB_K, DB_V>{

    private final Cache<String, String> LOCAL_CACHE = Caffeine.newBuilder()
            .initialCapacity(1024) // 初始容量
            .maximumSize(10_000L) // 最大条数
            .expireAfterWrite(Duration.ofMinutes(5)) // 过期时间
            .build();

    private String prefix = "";

    public LocalCacheStringManager() {
    }

    public LocalCacheStringManager(String prefix) {
        this.prefix = prefix;
    }

    @Override
    protected String buildCacheKey(DB_K DBK) {
        String queryCondition = JSONUtil.toJsonStr(DBK);
        String hashKey = DigestUtils.md5DigestAsHex(queryCondition.getBytes());
        return String.format(this.prefix, hashKey);
    }

    @Override
    protected String getFromCache(String key) {
        return LOCAL_CACHE.getIfPresent(key);
    }

    @Override
    protected void putToCache(String key, DB_V value) {
        String newCacheValue = JSONUtil.toJsonStr(value);
        LOCAL_CACHE.put(key, newCacheValue);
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
