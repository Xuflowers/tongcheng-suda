package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.AcceptSwitchRequest;
import com.tongcheng.suda.dto.IncomeSummary;
import com.tongcheng.suda.dto.RiderOverview;
import com.tongcheng.suda.dto.RiderProfileView;
import com.tongcheng.suda.service.RiderProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 骑手工作台接口：首页数字卡片、我的收入、骑手资料与接单开关。
 * 当前骑手由 JWT 拦截器解析后放入 UserContext。
 */
@RestController
@RequestMapping("/rider")
public class RiderProfileController {

    private final RiderProfileService riderProfileService;

    public RiderProfileController(RiderProfileService riderProfileService) {
        this.riderProfileService = riderProfileService;
    }

    @GetMapping("/overview")
    public Result<RiderOverview> overview() {
        return Result.success(riderProfileService.overview(UserContext.requireUserId()));
    }

    @GetMapping("/income")
    public Result<IncomeSummary> income() {
        return Result.success(riderProfileService.income(UserContext.requireUserId()));
    }

    @GetMapping("/profile")
    public Result<RiderProfileView> profile() {
        return Result.success(riderProfileService.profile(UserContext.requireUserId()));
    }

    @PutMapping("/accept-switch")
    public Result<RiderProfileView> switchAccept(@Valid @RequestBody AcceptSwitchRequest request) {
        return Result.success(riderProfileService.switchAccept(UserContext.requireUserId(),
                request.getEnabled()));
    }
}
