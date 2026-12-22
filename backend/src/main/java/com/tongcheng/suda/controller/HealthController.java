package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查接口，用于验证脚手架启动成功与前后端连通。
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("service", "tongcheng-suda");
        data.put("status", "UP");
        data.put("time", LocalDateTime.now());
        return Result.success(data);
    }
}
