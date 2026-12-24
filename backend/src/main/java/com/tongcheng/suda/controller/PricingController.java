package com.tongcheng.suda.controller;

import com.tongcheng.suda.common.Result;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.entity.PricingRule;
import com.tongcheng.suda.service.PricingRuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端计价规则接口：查看与修改四段计价参数。
 * 当前管理员由 JWT 拦截器解析后放入 UserContext。
 */
@RestController
@RequestMapping("/admin/pricing")
public class PricingController {

    private final PricingRuleService pricingRuleService;

    public PricingController(PricingRuleService pricingRuleService) {
        this.pricingRuleService = pricingRuleService;
    }

    @GetMapping
    public Result<PricingRule> getPricingRule() {
        UserContext.requireUserId();
        return Result.success(pricingRuleService.getRule());
    }

    @PutMapping
    public Result<PricingRule> updatePricingRule(@Valid @RequestBody PricingRule rule) {
        UserContext.requireUserId();
        return Result.success(pricingRuleService.updateRule(rule));
    }
}
