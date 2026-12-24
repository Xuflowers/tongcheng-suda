package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.CurrentUser;
import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.entity.PricingRule;
import com.tongcheng.suda.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端计价规则接口：查看与修改四段计价参数。
 * 登录态尚未由账号模块提供，暂时以 X-User-Id 请求头标识当前管理员。
 */
@RestController
@RequestMapping("/admin/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping
    public Result<PricingRule> getPricingRule(
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        CurrentUser.require(userId);
        return Result.success(pricingService.getRule());
    }

    @PutMapping
    public Result<PricingRule> updatePricingRule(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @Valid @RequestBody PricingRule rule) {
        CurrentUser.require(userId);
        return Result.success(pricingService.updateRule(rule));
    }
}
