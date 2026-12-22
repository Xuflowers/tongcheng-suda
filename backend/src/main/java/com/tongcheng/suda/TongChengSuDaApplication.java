package com.tongcheng.suda;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 同城速送平台启动类。
 * MapperScan 统一扫描持久层接口，避免在每个 Mapper 上重复注解。
 */
@SpringBootApplication
@MapperScan("com.tongcheng.suda.mapper")
public class TongChengSuDaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TongChengSuDaApplication.class, args);
    }
}
