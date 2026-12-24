package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.CurrentUser;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.dto.AcceptSwitchRequest;
import com.tongcheng.suda.dto.IncomeSummary;
import com.tongcheng.suda.dto.RiderOverview;
import com.tongcheng.suda.dto.RiderProfileView;
import com.tongcheng.suda.service.RiderProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 骑手工作台接口：我的收入、骑手资料、接单开关。
 * 登录态尚未由账号模块提供，暂时以 X-User-Id 请求头标识当前骑手。
 */
@RestController
@RequestMapping("/rider")
public class RiderProfileController {

    private final RiderProfileService riderProfileService;

    public RiderProfileController(RiderProfileService riderProfileService) {
        this.riderProfileService = riderProfileService;
    }

    @GetMapping("/overview")
    public Result<RiderOverview> overview(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.success(riderProfileService.overview(CurrentUser.require(userId)));
    }

    @GetMapping("/income")
    public Result<IncomeSummary> income(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.success(riderProfileService.income(CurrentUser.require(userId)));
    }

    @GetMapping("/profile")
    public Result<RiderProfileView> profile(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.success(riderProfileService.profile(CurrentUser.require(userId)));
    }

    @PutMapping("/accept-switch")
    public Result<RiderProfileView> switchAccept(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @Valid @RequestBody AcceptSwitchRequest request) {
        return Result.success(riderProfileService.switchAccept(CurrentUser.require(userId), request.getEnabled()));
    }
}
