package com.wumi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wumi.mapper")
public class WumiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WumiApplication.class, args);
    }
}
