package com.wumi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用启动类，开启定时任务与异步支持并扫描 Mapper 接口
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
@MapperScan("com.wumi.mapper")
public class WumiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WumiApplication.class, args);
    }
}
