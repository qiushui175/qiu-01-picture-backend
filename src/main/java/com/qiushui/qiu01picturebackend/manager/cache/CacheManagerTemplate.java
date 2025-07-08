package com.qiushui.qiu01picturebackend.manager.cache;

import reactor.util.annotation.Nullable;

import java.util.function.Function;

/**
 * @author qiu
 * @version 1.0
 * @className CacheManagerTemplate
 * @packageName com.qiushui.qiu01picturebackend.manager.cache
 * @Description
 * @date 2025/7/7 13:23
 * @since 1.0
 */
public abstract class CacheManagerTemplate<K, V, DB_K, DB_V> {

    /**
     * 通用缓存获取方法
     *
     * @param dbKey    原始键对象（如查询条件DTO）
     * @param dbLoader  数据库加载逻辑，输入为构建后的缓存键K，返回DB_V
     * @return 缓存值
     */
    public DB_V get(
            DB_K dbKey,
            Function<DB_K, DB_V> dbLoader,
            Class<DB_V> beanClass
    ) {
        // 1. 构建缓存键
        K key = buildCacheKey(dbKey);
        if (key == null) {
            throw new IllegalArgumentException("Cache key cannot be null");
        }

        // 2. 尝试从缓存读取
        V value = getFromCache(key);
        if (value != null) {
            return convertToResult(value, beanClass);
        }

        // 3. 缓存未命中，调用DB加载
        DB_V dbResult = dbLoader.apply(dbKey);

        // 空值也设置来解决缓存穿透
//        if (dbResult == null) {
//            return null;
//        }

        // 5. 写入缓存
        putToCache(key, dbResult);
        return dbResult;
    }

    // 由子类实现的抽象方法

    /**
     * 构建缓存的键
     * @param DBK 存储请求对象
     * @return 缓存查询键
     */
    protected abstract K buildCacheKey(DB_K DBK);

    /**
     * 通过键获取缓存中的值
     * @param key 键
     * @return 有数据则返回键对应的值，否则返回null
     */
    protected abstract V getFromCache(K key);

    /**
     * 将对象存储到缓存中
     * @param key 缓存查询键
     * @param value 要存储的对象
     */
    protected abstract void putToCache(K key, DB_V value);

    /**
     * 将存储结果转化成为对象
     * @param value 值
     * @return 原始对象
     */
    protected abstract DB_V convertToResult(V value, Class<DB_V> beanClass);
}
