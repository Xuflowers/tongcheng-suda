package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.entity.PricingRule;
import com.tongcheng.suda.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端计价规则接口：查看与修改四段计价参数。
 */
@RestController
@RequestMapping("/admin/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping
    public Result<PricingRule> getPricingRule() {
        return Result.success(pricingService.getRule());
    }

    @PutMapping
    public Result<PricingRule> updatePricingRule(@Valid @RequestBody PricingRule rule) {
        return Result.success(pricingService.updateRule(rule));
    }
}
