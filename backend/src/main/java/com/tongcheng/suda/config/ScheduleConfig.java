package com.tongcheng.suda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

/**
 * 定时任务与时钟：时钟以 Bean 提供，测试可替换为固定时钟。
 */
@Configuration
@EnableScheduling
public class ScheduleConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
