package com.qiushui.qiu01picturebackend;

import com.qiushui.qiu01picturebackend.config.ShardingConfig;
import org.apache.shardingsphere.spring.boot.ShardingSphereAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.Async;


// 这里排除了分库分表
@SpringBootApplication(exclude = {ShardingSphereAutoConfiguration.class})
@Async
@MapperScan("com.qiushui.qiu01picturebackend.mapper") // 配置扫描的包
@EnableAspectJAutoProxy(exposeProxy = true) // 暴露代理
public class Qiu01PictureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(Qiu01PictureBackendApplication.class, args);
    }

}
