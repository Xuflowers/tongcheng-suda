package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.CurrentUser;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.StatsOverview;
import com.tongcheng.suda.service.StatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 管理端统计看板接口：当日订单量、完成率、配送费总额与骑手排行榜。
 * 登录态尚未由账号模块提供，暂时以 X-User-Id 请求头标识当前管理员。
 */
@RestController
@RequestMapping("/admin/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<StatsOverview> overview(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        CurrentUser.require(userId);
        return Result.success(statsService.overview(date));
    }
}
