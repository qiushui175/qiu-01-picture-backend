package com.qiushui.qiu01picturebackend.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.config.algorithm.AlgorithmConfiguration;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.StandardShardingStrategyConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;  // 注意这里的包名修正
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

// 暂时去除分库分表
//@Configuration  // 缺少的注解，必须添加
public class ShardingConfig {

    @Value("${spring.datasource.driver-class-name}")
    private String DATASOURCE_DRIVER_CLASS_NAME;

    @Value("${spring.datasource.url}")
    private String DATASOURCE_URL;

    @Value("${spring.datasource.username}")
    private String DATASOURCE_USERNAME;

    @Value("${spring.datasource.password}")
    private String DATASOURCE_PASSWORD;

    @Bean
    public DataSource dataSource() throws SQLException {
        // 1. 配置实际数据源
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(DATASOURCE_URL);
        hikariConfig.setUsername(DATASOURCE_USERNAME);
        hikariConfig.setPassword(DATASOURCE_PASSWORD);
        hikariConfig.setDriverClassName(DATASOURCE_DRIVER_CLASS_NAME);

        // 使用正确的数据源类型
        HikariDataSource actualDataSource = new HikariDataSource(hikariConfig);

        // 封装数据源Map
        Map<String, DataSource> dataSourceMap = new HashMap<>();
        dataSourceMap.put("qiu_picture", actualDataSource);  // 键要与后续配置保持一致

        // 2. 配置分片规则
        ShardingRuleConfiguration shardingRuleConfig = new ShardingRuleConfiguration();

        // 3. 配置表规则 - 注意实际数据节点格式
        ShardingTableRuleConfiguration tableRuleConfig = new ShardingTableRuleConfiguration(
                "picture",  // 逻辑表名
                "qiu_picture.picture"  // 初始实际数据节点，可动态扩展
        );
        // 设置表分片策略
        tableRuleConfig.setTableShardingStrategy(
                new StandardShardingStrategyConfiguration(
                        "spaceId",  // 分片列
                        "picture_sharding_algorithm"  // 分片算法名称
                )
        );
        shardingRuleConfig.getTables().add(tableRuleConfig);

        // 4. 配置分片算法
        Properties props = new Properties();
        props.setProperty("strategy", "STANDARD");
        props.setProperty("algorithmClassName", "com.qiushui.qiu01picturebackend.manager.sharding.PictureShardingAlgorithm");
        shardingRuleConfig.getShardingAlgorithms().put(
                "picture_sharding_algorithm",
                new AlgorithmConfiguration("CLASS_BASED", props)
        );

        // 5. 添加 ShardingSphere 全局属性（对应配置文件中的 shardingsphere.props）
        Properties globalProps = new Properties();
        globalProps.setProperty("sql-show", "true"); // 开启SQL显示

        // 5. 创建并返回ShardingSphere数据源
        return ShardingSphereDataSourceFactory.createDataSource(
                dataSourceMap,  // 数据源Map
                Collections.singleton(shardingRuleConfig),  // 分片规则
                globalProps
        );
    }
}
