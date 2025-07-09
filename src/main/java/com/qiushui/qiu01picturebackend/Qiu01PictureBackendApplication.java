package com.qiushui.qiu01picturebackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.Async;

@SpringBootApplication
@Async
@MapperScan("com.qiushui.qiu01picturebackend.mapper") // 配置扫描的包
@EnableAspectJAutoProxy(exposeProxy = true) // 暴露代理
public class Qiu01PictureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(Qiu01PictureBackendApplication.class, args);
    }

}
