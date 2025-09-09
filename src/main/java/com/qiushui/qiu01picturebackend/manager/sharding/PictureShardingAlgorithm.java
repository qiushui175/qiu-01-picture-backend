package com.qiushui.qiu01picturebackend.manager.sharding;

import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;

/**
 * @author qiu
 * @version 1.0
 * @className PictureShardingAlgorithm
 * @packageName com.qiushui.qiu01picturebackend.manager.sharding
 * @Description
 * @date 2025/9/9 12:21
 * @since 1.0
 */
//@Component
public class PictureShardingAlgorithm implements StandardShardingAlgorithm<Long> {

    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Long> preciseShardingValue) {
        Long spaceId = preciseShardingValue.getValue();
        String logicTableName = preciseShardingValue.getLogicTableName();
        // spaceId 为 null 表示查询所有图片
        if (spaceId == null) {
            return logicTableName;
        }
        // 根据 spaceId 动态生成分表名
        String realTableName = "picture_" + spaceId;
        if (availableTargetNames.contains(realTableName)) {
            return realTableName;
        } else {
            return logicTableName;
        }
    }

    @Override
    public Collection<String> doSharding(Collection<String> collection, RangeShardingValue<Long> rangeShardingValue) {
        return new ArrayList<>();
    }

    @Override
    public Properties getProps() {
        return null;
    }

    private Properties props;
    @Override
    public void init(Properties properties) {
        this.props = properties;  // 保存属性
        // 可以在这里验证必要的属性是否存在
        if (properties == null || !properties.containsKey("strategy")) {
            throw new IllegalArgumentException("Properties 'strategy' is required for class based sharding strategy");
        }
    }

    // 新增getType()方法，返回算法类型
    @Override
    public String getType() {
        return "CLASS_BASED";
    }
}